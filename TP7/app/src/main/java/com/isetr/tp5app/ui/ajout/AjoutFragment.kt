package com.isetr.tp5app.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.R
import com.isetr.tp5app.data.Etudiant
import com.isetr.tp5app.databinding.FragmentAjoutBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class AjoutFragment : Fragment() {

    private var _binding: FragmentAjoutBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val app = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(app.repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.boutonAjouter.setOnClickListener {

            val id = binding.iden.text.toString()
            val nom = binding.nom.text.toString().trim()
            val prenom = binding.prenom.text.toString().trim()
            val email = binding.mail.text.toString().trim()
            val password = binding.password.text.toString()
            val classe = binding.classe.text.toString().trim()

            if (id.isBlank() || nom.isBlank() ||
                prenom.isBlank() || email.isBlank() ||
                password.isBlank() || classe.isBlank()
            ) {
                Toast.makeText(
                    requireContext(),
                    "Veuillez remplir tous les champs",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val etudiant = Etudiant(
                id = id.toIntOrNull() ?: return@setOnClickListener,
                nom = nom,
                prenom = prenom,
                email = email,
                password = password,
                classe = classe,
                genre = "M"
            )

            etudiantViewModel.resetOperationSuccess()
            etudiantViewModel.addEtudiant(etudiant)
        }

        etudiantViewModel.operationSuccess.observe(viewLifecycleOwner) { success ->

            if (success == true) {
                Toast.makeText(
                    requireContext(),
                    "Etudiant ajouté avec succès",
                    Toast.LENGTH_SHORT
                ).show()

                etudiantViewModel.resetOperationSuccess()

                findNavController().navigate(
                    R.id.action_nav_ajout_to_nav_liste
                )
            } else if (success == false) {
                Toast.makeText(
                    requireContext(),
                    etudiantViewModel.errorMessage.value
                        ?: "Erreur lors de l'ajout",
                    Toast.LENGTH_LONG
                ).show()

                etudiantViewModel.resetOperationSuccess()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
