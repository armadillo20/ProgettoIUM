package com.example.iffitness.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.iffitness.R
import com.example.iffitness.UserManager

class RegisterFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.login_fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etUsername = view.findViewById<EditText>(R.id.etNewUsername)
        val etEmail = view.findViewById<EditText>(R.id.etNewEmail)
        val etPassword = view.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = view.findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = view.findViewById<Button>(R.id.btnRegister)
        val tvBackToLogin = view.findViewById<TextView>(R.id.tvBackToLogin)

        btnRegister.setOnClickListener {
            val Username = etUsername.text.toString()
            val Email = etEmail.text.toString()
            val Password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (Username.isNotEmpty() && Password.isNotEmpty() && confirmPassword.isNotEmpty()
                && Email.isNotEmpty()) {
                if (Password == confirmPassword) {
                    if (UserManager.getUser(Username) == null) {
                        (requireActivity() as RegisterActivity).user =
                            UserManager.User( Username, Email,Password)
                        (requireActivity() as RegisterActivity)
                            .replaceFragment(PersonalDataFragment())
                    } else {
                        Toast.makeText(requireContext(), "Lo username non è disponibile!",
                            Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Le password non corrispondono!",
                        Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Compila tutti i campi!",
                    Toast.LENGTH_SHORT).show()
            }
        }

        tvBackToLogin.setOnClickListener {
            (requireActivity() as RegisterActivity).navigateToLogin()
        }
    }
}