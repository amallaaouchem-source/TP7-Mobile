package com.isetr.tp5app.ui.Details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentProfileBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val app = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(app.repository)
    }

    private var selectedCin: Int = -1
    private var pendingAction: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        android.util.Log.d("PROFILE", "ProfileFragment affiché")
        super.onViewCreated(view, savedInstanceState)

        etudiantViewModel.setudiants.observe(viewLifecycleOwner) { etudiant ->

            if (etudiant != null) {
                selectedCin = etudiant.id

                binding.editCin.setText(etudiant.id.toString())
                binding.editNom.setText(etudiant.nom)
                binding.editPrenom.setText(etudiant.prenom)
                binding.editEmail.setText(etudiant.email)
                binding.editPassword.setText(etudiant.password)
                binding.editClasse.setText(etudiant.classe)
            }
        }

        binding.btnUpdate.setOnClickListener {
            updateEtudiant()
        }

        binding.btnDelete.setOnClickListener {
            confirmDelete()
        }

        etudiantViewModel.operationSuccess.observe(viewLifecycleOwner) { success ->

            if (success == true) {

                when (pendingAction) {

                    "UPDATE" -> {
                        Toast.makeText(
                            requireContext(),
                            "Etudiant modifié avec succès",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    "DELETE" -> {
                        Toast.makeText(
                            requireContext(),
                            "Etudiant supprimé avec succès",
                            Toast.LENGTH_SHORT
                        ).show()

                        findNavController().navigate(
                            R.id.action_nav_profile_to_nav_liste
                        )
                    }
                }

                pendingAction = null
                etudiantViewModel.resetOperationSuccess()

            } else if (success == false) {

                Toast.makeText(
                    requireContext(),
                    etudiantViewModel.errorMessage.value
                        ?: "Une erreur est survenue",
                    Toast.LENGTH_LONG
                ).show()

                pendingAction = null
                etudiantViewModel.resetOperationSuccess()
            }
        }
    }

    private fun updateEtudiant() {

        val nom = binding.editNom.text.toString().trim()
        val prenom = binding.editPrenom.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()
        val password = binding.editPassword.text.toString()
        val classe = binding.editClasse.text.toString().trim()

        if (nom.isEmpty() || prenom.isEmpty() ||
            email.isEmpty() || password.isEmpty() ||
            classe.isEmpty()
        ) {
            Toast.makeText(
                requireContext(),
                "Veuillez remplir tous les champs",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val etudiant = etudiantViewModel.setudiants.value

        if (etudiant != null) {

            val updatedEtudiant = etudiant.copy(
                nom = nom,
                prenom = prenom,
                email = email,
                password = password,
                classe = classe
            )

            pendingAction = "UPDATE"
            etudiantViewModel.updateEtudiant(updatedEtudiant)
        }
    }

    private fun confirmDelete() {

        AlertDialog.Builder(requireContext())
            .setTitle("Confirmation")
            .setMessage("Voulez-vous vraiment supprimer cet étudiant ?")
            .setPositiveButton("Oui") { _, _ ->

                pendingAction = "DELETE"
                etudiantViewModel.deleteEtudiant(selectedCin)
            }
            .setNegativeButton("Non", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
