package com.isetr.tp5app.data

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Etudiant(
    @SerializedName("cin")
    var id: Int,

    @SerializedName("nom")
    var nom: String,

    @SerializedName("prenom")
    var prenom: String,

    @SerializedName("mail")
    var email: String,

    @SerializedName("password")
    var password: String,

    @SerializedName("classe")
    var classe: String?,

    var genre: String? = "M"
) : Serializable