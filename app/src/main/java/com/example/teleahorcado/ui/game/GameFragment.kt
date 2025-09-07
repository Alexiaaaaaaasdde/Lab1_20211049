package com.example.teleahorcado.ui.game

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.*
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import com.example.teleahorcado.R
import com.example.teleahorcado.data.StatsRepo
import com.google.android.material.button.MaterialButton
import java.util.Locale
import kotlin.random.Random
import androidx.core.content.ContextCompat
import android.widget.Button

class GameFragment : Fragment() {

    private lateinit var tvHeader: TextView
    private lateinit var tvWord: TextView
    private lateinit var grid: GridLayout
    private lateinit var btnNew: MaterialButton

    private lateinit var ivHead: ImageView
    private lateinit var ivTorso: ImageView
    private lateinit var ivArmLeft: ImageView
    private lateinit var ivArmRight: ImageView
    private lateinit var ivLegLeft: ImageView
    private lateinit var ivLegRight: ImageView

    private var menuRef: Menu? = null

    private var playerName = ""
    private var selectedTheme = ""

    private var secret = ""
    private val guessed = mutableSetOf<Char>()
    private var wrong = 0
    private val MAX_ERRORS = 6

    // tiempo
    private var startedAt = 0L
    private var finished = false

    // comodín
    private var streak = 0
    private var hints = 0
    private val STREAK_FOR_HINT = 4

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(v: View, savedInstanceState: Bundle?) {
        tvHeader = v.findViewById(R.id.tvHeader)
        tvWord   = v.findViewById(R.id.tvWord)
        grid     = v.findViewById(R.id.gridLetters)
        btnNew   = v.findViewById(R.id.btnNewGame)

        ivHead   = v.findViewById(R.id.ivHead)
        ivTorso  = v.findViewById(R.id.ivTorso)
        ivArmLeft= v.findViewById(R.id.ivArmLeft)
        ivArmRight= v.findViewById(R.id.ivArmRight)
        ivLegLeft= v.findViewById(R.id.ivLegLeft)
        ivLegRight= v.findViewById(R.id.ivLegRight)

        playerName = arguments?.getString("playerName").orEmpty()
        selectedTheme = arguments?.getString("selectedTheme").orEmpty()

        StatsRepo.beginSession(playerName)
        tvHeader.text = "Jugador: $playerName • Tema: $selectedTheme"

        btnNew.setOnClickListener { startNewGame(cancelIfRunning = true) }

        attachMenu()
        startNewGame(cancelIfRunning = false)
    }

    //  Menú
    private fun attachMenu() {
        val host: MenuHost = requireActivity()
        host.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_game, menu)
                menuRef = menu
                updateHintTitle()
            }
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_hint -> { useHint(); true }
                    R.id.action_stats -> {
                        findNavController().navigate(R.id.action_gameFragment_to_statsFragment)
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun updateHintTitle() {
        menuRef?.findItem(R.id.action_hint)?.title = "☆ ${hints}/${streak}"
    }

    // Juego
    private fun startNewGame(cancelIfRunning: Boolean) {
        if (cancelIfRunning && startedAt != 0L && !finished) {
            val secs = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
            StatsRepo.add(StatsRepo.Outcome.CANCEL, secs)
        }
        finished = false
        wrong = 0
        streak = 0
        guessed.clear()
        secret = pickWordForTheme(selectedTheme).uppercase(Locale("es", "ES"))
        startedAt = System.currentTimeMillis()

        buildKeyboard()
        updateWordUI()
        updateHangmanUI()
        updateHintTitle()
    }

    private fun pickWordForTheme(theme: String): String {
        val redes = listOf("ROUTER","SWITCH","LATENCIA","SUBRED","PAQUETE")
        val ciber = listOf("FIREWALL","CIFRADO","MALWARE","PHISHING","ANTIVIRUS")
        val fibra = listOf("FIBRA","OPTICA","TRAFICO","ENLACE","BACKBONE")
        val pool = when (theme.uppercase()) {
            "REDES" -> redes
            "CIBERSEGURIDAD" -> ciber
            "FIBRA ÓPTICA", "FIBRA OPTICA", "FIBRA" -> fibra
            else -> redes + ciber + fibra
        }
        return pool[Random.nextInt(pool.size)]
    }

    private fun onLetterPressed(ch: Char) {
        if (finished) return

        if (secret.contains(ch)) {
            guessed += ch
            streak++
            if (streak >= STREAK_FOR_HINT) {
                hints++
                streak = 0
            }
            updateWordUI()
            updateHintTitle()
            if (isWordComplete()) {
                endGame(win = true)
            }
        } else {
            streak = 0
            wrong++
            updateHintTitle()
            updateHangmanUI()
            if (wrong >= MAX_ERRORS) {
                endGame(win = false)
            }
        }
    }

    private fun isWordComplete(): Boolean =
        secret.all { it == ' ' || guessed.contains(it) }

    private fun endGame(win: Boolean) {
        finished = true
        val secs = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
        StatsRepo.add(if (win) StatsRepo.Outcome.WIN else StatsRepo.Outcome.LOSE, secs)

        val title = if (win) "🥳 ¡Bien!" else "💀 Fin del juego"
        val msg   = (if (win) "¡Ganaste! " else "Perdiste. ") +
                "La palabra era $secret\nTiempo: ${secs}s"

        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(msg)
            .setCancelable(false)
            .setNegativeButton("Salir", null)
            .setPositiveButton("Nuevo juego") { _, _ -> startNewGame(cancelIfRunning = false) }
            .show()
    }

    // Comodín
    private fun useHint() {
        if (finished) return
        if (hints <= 0) {
            AlertDialog.Builder(requireContext())
                .setMessage("Aún no tienes comodines. Acierta ${STREAK_FOR_HINT} letras seguidas para ganar 1⭐.")
                .setPositiveButton("Ok", null)
                .show()
            return
        }
        val candidates = secret.toSet()
            .filter { it != ' ' && !guessed.contains(it) }
        if (candidates.isEmpty()) return

        val reveal = candidates.random()
        hints--
        guessed += reveal
        updateWordUI()
        updateHintTitle()
        if (isWordComplete()) {
            endGame(win = true)
        }
    }

    // UI
    private fun updateWordUI() {
        val shown = buildString {
            for (c in secret) {
                append(if (guessed.contains(c)) c else '_')
                append(' ')
            }
        }
        tvWord.text = shown.trim()
    }

    private fun updateHangmanUI() {
        ivHead.visibility    = if (wrong >= 1) View.VISIBLE else View.GONE
        ivTorso.visibility   = if (wrong >= 2) View.VISIBLE else View.GONE
        ivArmLeft.visibility = if (wrong >= 3) View.VISIBLE else View.GONE
        ivArmRight.visibility= if (wrong >= 4) View.VISIBLE else View.GONE
        ivLegLeft.visibility = if (wrong >= 5) View.VISIBLE else View.GONE
        ivLegRight.visibility= if (wrong >= 6) View.VISIBLE else View.GONE
    }


    private fun buildKeyboard() {
        grid.removeAllViews()

        val keyW = resources.getDimensionPixelSize(R.dimen.key_w)
        val keyH = resources.getDimensionPixelSize(R.dimen.key_h)
        val pad  = resources.getDimensionPixelSize(R.dimen.key_pad)
        val alphabet = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ"

        for (ch in alphabet) {
            val b = Button(requireContext()).apply {
                text = ch.toString()
                isAllCaps = false
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = Typeface.DEFAULT_BOLD

                // ¡claves para que SIEMPRE se vea!
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                isEnabled = true
                alpha = 1f
                background = null

                layoutParams = GridLayout.LayoutParams().apply {
                    width = keyW
                    height = keyH
                    setMargins(pad, pad, pad, pad)
                }

                setOnClickListener {
                    isEnabled = false
                    onLetterPressed(ch)
                }
            }
            grid.addView(b)
        }
    }

}
