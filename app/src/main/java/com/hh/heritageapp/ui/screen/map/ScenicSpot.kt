package com.hh.heritageapp.ui.screen.map

import android.os.Parcel
import android.os.Parcelable

data class ScenicSpot(
    val id: String,
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val summary: String,
    val detail: String,
    val imageUrl: String? = null,
    val yearRecognized: String? = null,
    val otherNames: String? = null,
    val region: String? = null,
    val category: String? = null,
) : Parcelable {

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(id)
        dest.writeString(name)
        dest.writeString(province)
        dest.writeDouble(latitude)
        dest.writeDouble(longitude)
        dest.writeString(summary)
        dest.writeString(detail)
        dest.writeString(imageUrl)
        dest.writeString(yearRecognized)
        dest.writeString(otherNames)
        dest.writeString(region)
        dest.writeString(category)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ScenicSpot> {
        override fun createFromParcel(parcel: Parcel): ScenicSpot = ScenicSpot(
            id = parcel.readString().orEmpty(),
            name = parcel.readString().orEmpty(),
            province = parcel.readString().orEmpty(),
            latitude = parcel.readDouble(),
            longitude = parcel.readDouble(),
            summary = parcel.readString().orEmpty(),
            detail = parcel.readString().orEmpty(),
            imageUrl = parcel.readString(),
            yearRecognized = parcel.readString(),
            otherNames = parcel.readString(),
            region = parcel.readString(),
            category = parcel.readString(),
        )

        override fun newArray(size: Int): Array<ScenicSpot?> = arrayOfNulls(size)
    }
}
