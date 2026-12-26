package com.example.lapanganku.uicontroller.route

import com.example.lapanganku.R

object DestinasiAdminLapangan : DestinasiNavigasi {
    override val route = "admin_lapangan"
    override val titleRes = R.string.judul_admin_lapangan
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