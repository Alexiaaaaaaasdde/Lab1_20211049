package com.example.teleahorcado.ui.stats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.teleahorcado.R
import com.example.teleahorcado.data.StatsRepo
import java.text.SimpleDateFormat
import java.util.*

class StatsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_stats, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvHeader = view.findViewById<TextView>(R.id.tvHeader)
        val container = view.findViewById<LinearLayout>(R.id.container)

        val df = SimpleDateFormat("dd/MM/yyyy — HH:mm", Locale("es", "ES"))
        val start = df.format(Date(StatsRepo.sessionStartMillis))
        val count = StatsRepo.history.size
        tvHeader.text = "Jugador: ${StatsRepo.playerName}\nInicio: $start\nCantidad de partidas: $count"

        container.removeAllViews()
        val green = ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark)
        val red   = ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
        val gray  = ContextCompat.getColor(requireContext(), android.R.color.darker_gray)

        StatsRepo.history.reversed().forEach { item ->
            val tv = TextView(requireContext()).apply {
                setTextColor(
                    when (item.outcome) {
                        StatsRepo.Outcome.WIN   -> green
                        StatsRepo.Outcome.LOSE  -> red
                        StatsRepo.Outcome.CANCEL-> gray
                    }
                )
                text = when (item.outcome) {
                    StatsRepo.Outcome.WIN   -> "Juego ${item.index}: Ganó / Tiempo: ${item.seconds}s"
                    StatsRepo.Outcome.LOSE  -> "Juego ${item.index}: Perdió / Tiempo: ${item.seconds}s"
                    StatsRepo.Outcome.CANCEL-> "Juego ${item.index}: Canceló / Tiempo: ${item.seconds}s"
                }
                textSize = 16f
                setPadding(8, 8, 8, 8)
            }
            container.addView(tv)
        }
    }
}


