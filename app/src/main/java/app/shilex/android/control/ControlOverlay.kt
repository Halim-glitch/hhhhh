package app.shilex.android.control

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import app.shilex.android.Branding
import app.shilex.android.Diag
import app.shilex.android.task.TaskTracker
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * JARVIS's own on-screen controls while it uses the phone: a "using your phone · Stop"
 * strip, and the Allow / Cancel card for risky taps. Only a real finger can press them;
 * ui_click never touches JARVIS's own windows.
 */
class ControlOverlay(private val service: AccessibilityService) {
    private val windows = service.getSystemService(WindowManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private var strip: View? = null
    private var card: View? = null
    private val hideStrip = Runnable { remove(strip).also { strip = null } }

    /** True while the Allow card is up; no taps by coordinates may run then. */
    @Volatile var confirming = false
        private set

    /** Set by the Stop button; cleared when a new voice session starts. */
    @Volatile var stopped = false

    /** Shows the strip for a few seconds after each action. */
    fun showActive() = main.post {
        if (strip == null) {
            strip = row(
                text("${Branding.ASSISTANT_NAME} is using your phone", 14f, Color.parseColor("#F5F8FF"), bold = true),
                styledButton("Stop", bg = Color.parseColor("#3A121C"), fg = Color.parseColor("#FF5C77"), border = Color.parseColor("#FF5C77")) {
                    stopped = true
                    Diag.i("control: stopped by the user")
                    remove(strip).also { strip = null }
                },
            ).apply {
                background = cardDrawable(Color.parseColor("#EC0D1422"), Color.parseColor("#00E5FF"), 28f)
            }.also { add(it, Gravity.TOP) }
        }
        main.removeCallbacks(hideStrip)
        main.postDelayed(hideStrip, STRIP_MS)
    }

    private var listening: View? = null

    /**
     * The hands-free listening indicator: a bright pill at the top while JARVIS hears a command.
     * Touches pass through it; it is not part of any numbered target list.
     */
    fun showListening(on: Boolean, text: String = "Listening… say a command") = main.post {
        remove(listening)
        listening = null
        if (!on) return@post
        listening = TextView(service).apply {
            this.text = "\uD83C\uDFA4  $text"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F5F8FF"))
            setPadding(PAD, PAD / 2, PAD, PAD / 2)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#EE0D1422"))
                cornerRadius = 64f
                setStroke(4, Color.parseColor("#00E5FF"))
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }.also { pill ->
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 120
            }
            runCatching { windows.addView(pill, params) }.onFailure { Diag.w("control: listening pill failed") }
        }
    }

    private val oneCard = Mutex()
    @Volatile private var pending: CompletableDeferred<Boolean>? = null

    /**
     * Asks the user to Allow [what]; false on Cancel, after 30 s, when the session ends or
     * while the phone is locked (the card can't be tapped over the lock screen). One card at
     * a time: a second risky tap waits for the first answer.
     */
    /** Like [confirm], and on Allow the single-use [ActionGate.Approval] for control [key]. */
    suspend fun approve(what: String, key: String): ActionGate.Approval? =
        if (confirm(what)) ActionGate.grant(key, android.os.SystemClock.elapsedRealtime()) else null

    suspend fun confirm(what: String): Boolean = oneCard.withLock {
        if (service.getSystemService(KeyguardManager::class.java).isKeyguardLocked) {
            Diag.i("control: risky tap cancelled (phone locked)")
            return@withLock false
        }
        val answer = CompletableDeferred<Boolean>().also { pending = it }
        TaskTracker.confirming(what)
        val box = withContext(Dispatchers.Main) {
            confirming = true
            LinearLayout(service).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(PAD, PAD, PAD, PAD)
                background = cardDrawable(Color.parseColor("#F20D1422"), Color.parseColor("#00E5FF"), 40f)
                addView(text("SAFETY CHECK · ${Branding.ASSISTANT_NAME} WANTS TO", 11.5f, Color.parseColor("#00E5FF"), bold = true))
                addView(text(what, 17f, Color.parseColor("#F5F8FF"), bold = true))
                addView(
                    row(
                        styledButton("Cancel", bg = Color.parseColor("#182236"), fg = Color.parseColor("#91A0B7"), border = Color.parseColor("#293852")) {
                            answer.complete(false)
                        },
                        styledButton("Allow", bg = Color.parseColor("#00E5FF"), fg = Color.parseColor("#04101B"), border = Color.parseColor("#35F2C5")) {
                            answer.complete(true)
                        },
                    ),
                )
                card = this
                add(this, Gravity.BOTTOM)
            }
        }
        val allowed = try {
            withTimeoutOrNull(CONFIRM_MS) { answer.await() } ?: false
        } finally {
            withContext(NonCancellable + Dispatchers.Main) {
                remove(box)
                if (card === box) card = null
                confirming = false
            }
            pending = null
        }
        Diag.i("control: risky tap ${if (allowed) "allowed" else "cancelled"}")
        TaskTracker.confirmed(allowed)
        allowed
    }

    /**
     * Hands one step to the user ("Enter your UPI PIN and pay"): a card at the top, so it
     * doesn't cover the app's own buttons, with Done and Stop. True on Done, false on Stop,
     * when the session ends or after [HANDOVER_MS]. The phone stays awake meanwhile.
     */
    suspend fun handover(what: String): Boolean = oneCard.withLock {
        val answer = CompletableDeferred<Boolean>().also { pending = it }
        val box = withContext(Dispatchers.Main) {
            LinearLayout(service).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(PAD, PAD * 2 / 3, PAD, PAD * 2 / 3)
                background = cardDrawable(Color.parseColor("#F20D1422"), Color.parseColor("#FFB454"), 40f)
                addView(text("YOUR TURN — ${Branding.ASSISTANT_NAME} WAITS", 11.5f, Color.parseColor("#FFB454"), bold = true))
                addView(text(what, 16.5f, Color.parseColor("#F5F8FF"), bold = true))
                addView(
                    row(
                        styledButton("Stop", bg = Color.parseColor("#3A121C"), fg = Color.parseColor("#FF5C77"), border = Color.parseColor("#FF5C77")) {
                            answer.complete(false)
                        },
                        styledButton("Done", bg = Color.parseColor("#FFB454"), fg = Color.parseColor("#1F1300"), border = Color.parseColor("#FFE0B2")) {
                            answer.complete(true)
                        },
                    ),
                )
                card = this
                add(this, Gravity.TOP)
            }
        }
        val done = try {
            withTimeoutOrNull(HANDOVER_MS) { answer.await() } ?: false
        } finally {
            withContext(NonCancellable + Dispatchers.Main) {
                remove(box)
                if (card === box) card = null
            }
            pending = null
        }
        Diag.i("control: handover ${if (done) "done" else "stopped"}")
        done
    }

    /** The session ended: a card still waiting counts as Cancel. */
    fun cancelPending() {
        pending?.complete(false)
    }

    fun hideAll() = main.post {
        remove(strip)
        remove(card)
        remove(listening)
        listening = null
        strip = null
        card = null
    }

    private fun add(view: View, gravity: Int) {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            // Keeps the screen on while JARVIS works in an app or waits for Allow, so the phone
            // doesn't lock halfway through a task (a 30 s screen timeout ends a ticket booking).
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.TRANSLUCENT,
        ).apply {
            this.gravity = gravity
            y = 48
        }
        runCatching { windows.addView(view, params) }.onFailure { Diag.w("control: overlay failed") }
    }

    private fun remove(view: View?) {
        if (view?.isAttachedToWindow == true) windows.removeView(view)
    }

    private fun cardDrawable(fill: Int, stroke: Int, radius: Float) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius
        setStroke(3, stroke)
    }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(service).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(8, 8, 8, 8)
    }

    private fun styledButton(label: String, bg: Int, fg: Int, border: Int, onTap: () -> Unit) = Button(service).apply {
        text = label
        isAllCaps = false
        setTextColor(fg)
        setTypeface(null, Typeface.BOLD)
        setPadding(36, 18, 36, 18)
        background = GradientDrawable().apply {
            setColor(bg)
            cornerRadius = 24f
            setStroke(2, border)
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply {
            setMargins(12, 8, 4, 4)
        }
        setOnClickListener { onTap() }
    }

    private fun row(vararg views: View) = LinearLayout(service).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL or Gravity.END
        setPadding(PAD / 2, 8, PAD / 2, 4)
        views.forEach(::addView)
    }

    private companion object {
        const val PAD = 36
        const val STRIP_MS = 60_000L // the user may be answering a question mid-task
        const val CONFIRM_MS = 30_000L
        const val HANDOVER_MS = 150_000L // under the session's 3-minute idle stop
    }
}
