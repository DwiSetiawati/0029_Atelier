package com.example.atelier.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.atelier.repositori.AplikasiAtelier

// Mengambil objek AplikasiAtelier agar ViewModel dapat memakai ContainerApp
fun CreationExtras.aplikasiAtelier(): AplikasiAtelier =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiAtelier

// Factory seluruh ViewModel; dependensi diambil dari ContainerApp
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SesiViewModel(aplikasiAtelier().container.repositoryAuth) }
        initializer { LoginViewModel(aplikasiAtelier().container.repositoryAuth) }
        initializer { ProfilViewModel(aplikasiAtelier().container.repositoryAuth) }
        initializer { BerandaViewModel(aplikasiAtelier().container.repositoryDashboard) }

        // Akun
        initializer { AkunViewModel(aplikasiAtelier().container.repositoryUser) }
        initializer { AkunFormViewModel(aplikasiAtelier().container.repositoryUser) }

        // Pesanan
        initializer { PesananViewModel(aplikasiAtelier().container.repositoryPesanan) }
        initializer {
            val container = aplikasiAtelier().container
            PesananDetailViewModel(
                createSavedStateHandle(),
                container.repositoryPesanan,
                container.repositoryFeedback,
                container.repositoryInvoice,
                container.penyimpananLokal
            )
        }
        initializer {
            val container = aplikasiAtelier().container
            PesananFormViewModel(
                container.repositoryPesanan,
                container.repositoryDesain,
                container.repositoryBahan,
                container.penyimpananLokal
            )
        }

        // Feedback
        initializer { FeedbackViewModel(aplikasiAtelier().container.repositoryFeedback) }
        initializer { FeedbackFormViewModel(aplikasiAtelier().container.repositoryFeedback) }

        // Katalog desain
        initializer {
            val container = aplikasiAtelier().container
            DesainViewModel(container.repositoryDesain, container.penyimpananLokal)
        }
        initializer {
            val container = aplikasiAtelier().container
            DesainDetailViewModel(createSavedStateHandle(), container.repositoryDesain, container.penyimpananLokal)
        }
        initializer {
            val container = aplikasiAtelier().container
            DesainFormViewModel(container.repositoryDesain, container.penyimpananLokal)
        }

        // Bahan
        initializer { BahanViewModel(aplikasiAtelier().container.repositoryBahan) }
        initializer { BahanDetailViewModel(createSavedStateHandle(), aplikasiAtelier().container.repositoryBahan) }
        initializer { BahanFormViewModel(aplikasiAtelier().container.repositoryBahan) }
        initializer { RiwayatBahanViewModel(createSavedStateHandle(), aplikasiAtelier().container.repositoryBahan) }

        // Invoice
        initializer { InvoiceViewModel(aplikasiAtelier().container.repositoryInvoice) }
        initializer {
            val container = aplikasiAtelier().container
            InvoiceDetailViewModel(createSavedStateHandle(), container.repositoryInvoice, container.penyimpananLokal)
        }

        // Laporan
        initializer {
            val container = aplikasiAtelier().container
            LaporanViewModel(container.repositoryLaporan, container.penyimpananLokal)
        }
    }
}
