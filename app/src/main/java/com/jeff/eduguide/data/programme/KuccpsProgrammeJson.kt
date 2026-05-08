package com.jeff.eduguide.data.programme

import com.google.gson.annotations.SerializedName

data class KuccpsProgrammeJson(
    @SerializedName("prog_code") val progCode: String? = null,
    @SerializedName("programme_name") val programmeName: String? = null,
    @SerializedName("institution") val institution: String? = null,
    @SerializedName("subject_1") val subject1: String? = null,
    @SerializedName("subject_2") val subject2: String? = null,
    @SerializedName("subject_3") val subject3: String? = null,
    @SerializedName("subject_4") val subject4: String? = null,
    @SerializedName("cutoff_2023") val cutoff2023: String? = null,
    @SerializedName("cutoff_2022") val cutoff2022: String? = null,
    @SerializedName("cutoff_2021") val cutoff2021: String? = null,
    @SerializedName("cutoff_2020") val cutoff2020: String? = null,
    @SerializedName("cutoff_2019") val cutoff2019: String? = null,
    @SerializedName("cutoff_2018") val cutoff2018: String? = null,
    @SerializedName("cutoff_2017") val cutoff2017: String? = null,
    @SerializedName("cutoff_2016") val cutoff2016: String? = null,
    @SerializedName("cutoff_2015") val cutoff2015: String? = null,
    @SerializedName("cutoff_2014") val cutoff2014: String? = null,
    @SerializedName("cutoff_2013") val cutoff2013: String? = null
)
