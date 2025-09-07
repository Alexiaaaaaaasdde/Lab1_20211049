package com.example.teleahorcado.ui.theme

import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.teleahorcado.R

class ThemeSelectFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.fragment_theme_select, container, false)

        val tvWelcome = v.findViewById<TextView>(R.id.tvWelcome)
        val rg = v.findViewById<RadioGroup>(R.id.rgThemes)
        val btn = v.findViewById<Button>(R.id.btnContinue)

        val playerName = arguments?.getString("playerName").orEmpty()
        tvWelcome.text = "Bienvenido $playerName"

        rg.setOnCheckedChangeListener { _, _ -> btn.isEnabled = true }

        btn.setOnClickListener {
            val theme = v.findViewById<RadioButton>(rg.checkedRadioButtonId).text.toString()
            val bundle = bundleOf(
                "playerName" to playerName,
                "selectedTheme" to theme
            )
            findNavController().navigate(R.id.action_themeSelectFragment_to_gameFragment, bundle)
        }
        return v
    }
}
