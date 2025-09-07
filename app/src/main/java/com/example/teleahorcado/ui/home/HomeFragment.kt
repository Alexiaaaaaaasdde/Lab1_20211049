package com.example.teleahorcado.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.teleahorcado.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class HomeFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.fragment_home, container, false)
        val etName = v.findViewById<TextInputEditText>(R.id.etName)
        val btnPlay = v.findViewById<MaterialButton>(R.id.btnPlay)

        etName.doOnTextChanged { t, _, _, _ -> btnPlay.isEnabled = !t.isNullOrBlank() }

        btnPlay.setOnClickListener {
            val bundle = bundleOf("playerName" to etName.text.toString())
            findNavController().navigate(R.id.action_homeFragment_to_themeSelectFragment, bundle)
        }
        return v
    }
}
