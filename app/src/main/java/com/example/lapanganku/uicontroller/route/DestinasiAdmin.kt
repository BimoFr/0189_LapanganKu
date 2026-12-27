package com.example.lapanganku.uicontroller.route

import com.example.lapanganku.R

object DestinasiAdminLapangan : DestinasiNavigasi {
    override val route = "admin_lapangan"
    override val titleRes = R.string.judul_admin_lapangan
}

object DestinasiTambahLapangan : DestinasiNavigasi {
    override val route = "admin_lapangan_tambah"
    override val titleRes = R.string.judul_tambah_lapangan
}

object DestinasiEditLapangan : DestinasiNavigasi {
    override val route = "admin_lapangan_edit"
    override val titleRes = R.string.judul_edit_lapangan
    const val lapanganIdArg = "lapanganId"
    val routeDenganArgs = "$route/{$lapanganIdArg}"

    fun buatRute(lapanganId: Int): String = "$route/$lapanganId"
}

object DestinasiAdminSlot : DestinasiNavigasi {
    override val route = "admin_slot"
    override val titleRes = R.string.judul_admin_slot
}

object DestinasiAdminBooking : DestinasiNavigasi {
    override val route = "admin_booking"
    override val titleRes = R.string.judul_admin_booking
}

object DestinasiAdminPembayaran : DestinasiNavigasi {
    override val route = "admin_pembayaran"
    override val titleRes = R.string.judul_admin_pembayaran
}

object DestinasiAdminProfil : DestinasiNavigasi {
    override val route = "admin_profil"
    override val titleRes = R.string.tab_profil
}