
package com.example.campusconnect.partA

import android.os.Parcel
import android.os.Parcelable

data class Student(
    val name: String,
    val matric: String,
    val cgpa: Double
) : Parcelable {

    // Write object data into Parcel
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeString(matric)
        parcel.writeDouble(cgpa)
    }

    override fun describeContents(): Int {
        return 0
    }

    // Read object data from Parcel
    companion object CREATOR : Parcelable.Creator<Student> {

        override fun createFromParcel(parcel: Parcel): Student {
            return Student(
                parcel.readString() ?: "",
                parcel.readString() ?: "",
                parcel.readDouble()
            )
        }

        override fun newArray(size: Int): Array<Student?> {
            return arrayOfNulls(size)
        }
    }
}

// Serializable version for comparison
data class StudentS(
    val name: String,
    val matric: String,
    val cgpa: Double
) : java.io.Serializable

// Student Repository
object StudentRepository {

    private val data = mapOf(
        1 to Student("Aina", "S12345", 3.65),
        2 to Student("Hakim", "S12346", 3.20)
    )

    fun find(id: Int): Student? = data[id]
}
