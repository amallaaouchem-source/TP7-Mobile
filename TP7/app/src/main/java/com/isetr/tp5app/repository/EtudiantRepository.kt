package com.isetr.tp5app.repository

import com.isetr.tp5app.data.Etudiant
import com.isetr.tp5app.data.EtudiantApi

class EtudiantRepository(
    private val api: EtudiantApi
) {

    suspend fun getAllEtudiants() =
        api.getEtudiants()

    suspend fun addEtudiant(etudiant: Etudiant) =
        api.addEtudiant(etudiant)

    suspend fun updateEtudiant(etudiant: Etudiant) =
        api.updateEtudiant(etudiant)

    suspend fun deleteEtudiant(cin: Int) =
        api.deleteEtudiant(cin)

    suspend fun getEtudiantByCin(cin: Int) =
        api.getEtudiantByCin(cin)
}