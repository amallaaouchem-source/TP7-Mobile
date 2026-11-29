
package com.isetr.tp5app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.tp5app.data.Etudiant
import com.isetr.tp5app.repository.EtudiantRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EtudiantViewModel(
    private val repository: EtudiantRepository
) : ViewModel() {

    private val _etudiants =
        MutableLiveData<MutableList<Etudiant>>()

    val etudiants: LiveData<MutableList<Etudiant>> = _etudiants

    private val _selectedEtudiant =
        MutableLiveData<Etudiant>()

    val setudiants: LiveData<Etudiant> = _selectedEtudiant

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _operationSuccess = MutableLiveData<Boolean?>()
    val operationSuccess: LiveData<Boolean?> = _operationSuccess

    init {
        getAllEtudiants()
    }

    fun selectEtudiant(etudiant: Etudiant) {
        _selectedEtudiant.value = etudiant
    }

    fun getAllEtudiants() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _errorMessage.postValue(null)

                val response = repository.getAllEtudiants()

                if (response.isSuccessful && response.body() != null) {
                    val list = response.body()!!.toMutableList()
                    _etudiants.postValue(list)

                    if (list.isEmpty()) {
                        _errorMessage.postValue("Aucun étudiant trouvé.")
                    }
                } else {
                    _errorMessage.postValue(
                        "Erreur serveur : ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                _errorMessage.postValue(
                    "Erreur de connexion à l'API."
                )
                Log.e("API_CALL", e.message ?: "Erreur", e)
            }
        }
    }

    fun addEtudiant(etudiant: Etudiant) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.addEtudiant(etudiant)

                if (response.isSuccessful) {
                    _operationSuccess.postValue(true)
                    getAllEtudiants()
                } else {
                    _operationSuccess.postValue(false)
                    _errorMessage.postValue(
                        "Erreur lors de l'ajout : ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                _operationSuccess.postValue(false)
                _errorMessage.postValue("Erreur réseau lors de l'ajout.")
            }
        }
    }

    fun updateEtudiant(etudiant: Etudiant) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.updateEtudiant(etudiant)

                if (response.isSuccessful) {
                    _operationSuccess.postValue(true)
                    _selectedEtudiant.postValue(etudiant)
                    getAllEtudiants()
                } else {
                    _operationSuccess.postValue(false)
                    _errorMessage.postValue(
                        "Erreur lors de la modification : ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                _operationSuccess.postValue(false)
                _errorMessage.postValue(
                    "Erreur réseau lors de la modification."
                )
            }
        }
    }

    fun deleteEtudiant(cin: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.deleteEtudiant(cin)

                if (response.isSuccessful) {
                    _operationSuccess.postValue(true)
                    getAllEtudiants()
                } else {
                    _operationSuccess.postValue(false)
                    _errorMessage.postValue(
                        "Erreur lors de la suppression : ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                _operationSuccess.postValue(false)
                _errorMessage.postValue(
                    "Erreur réseau lors de la suppression."
                )
            }
        }
    }

    fun resetOperationSuccess() {
        _operationSuccess.value = null
    }
}
