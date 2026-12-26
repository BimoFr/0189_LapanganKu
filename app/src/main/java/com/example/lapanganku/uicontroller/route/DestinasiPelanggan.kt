package com.example.lapanganku.uicontroller.route

import com.example.lapanganku.R

object DestinasiBerandaPelanggan : DestinasiNavigasi {
    override val route = "pelanggan_beranda"
    override val titleRes = R.string.tab_beranda
}

object DestinasiBookingPelanggan : DestinasiNavigasi {
    override val route = "pelanggan_booking"
    override val titleRes = R.string.tab_booking
}

object DestinasiProfilPelanggan : DestinasiNavigasi {
    override val route = "pelanggan_profil"
    override val titleRes = R.string.tab_profil
}