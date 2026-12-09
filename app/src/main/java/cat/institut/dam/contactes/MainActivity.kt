package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * MainActivity — la llista de contactes.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView

    private lateinit var adapter: ContacteAdapter
    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        rvContactes = findViewById(R.id.rvContactes)

        adapter = ContacteAdapter(
            onContacteClick = { contacte ->
                val intent = Intent(this, ContacteDetallActivity::class.java)
                intent.putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
                startActivity(intent)
            },
            onFavoritClick = { contacte ->
                ContactesRepository.alternaFavorit(contacte.id)
            }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        etCerca.doAfterTextChanged {
            mostraLlista()
        }

        btnActualitza.setOnClickListener {
            carrega()
        }

        carrega()
    }

    override fun onResume() {
        super.onResume()
        // al volver de la ficha se repinta para que salga bien el favorito
        mostraLlista()
    }

    private fun mostraLlista() {
        val filtrats = ContactesRepository.cerca(etCerca.text.toString())
        adapter.actualitza(filtrats)

        if (filtrats.isEmpty() && ContactesRepository.llista.isNotEmpty()) {
            txtBuit.setText(R.string.txt_buit_cerca)
            txtBuit.visibility = View.VISIBLE
        } else if (filtrats.isEmpty()) {
            txtBuit.setText(R.string.txt_buit)
            txtBuit.visibility = View.VISIBLE
        } else {
            txtBuit.visibility = View.GONE
        }
    }

    private fun carrega() {
        pbCarga.visibility = View.VISIBLE
        btnActualitza.isEnabled = false
        txtAvis.visibility = View.GONE

        // la peticion va en otro hilo y el resultado vuelve al principal con el handler
        Thread {
            var contactes: List<Contacte>?
            var senseXarxa = false

            try {
                contactes = ContactesService.desDeXarxa()
            } catch (e: Exception) {
                senseXarxa = true
                try {
                    contactes = ContactesService.desDeRecurs(this)
                } catch (e2: Exception) {
                    contactes = null
                }
            }

            filPrincipal.post {
                pbCarga.visibility = View.GONE
                btnActualitza.isEnabled = true

                if (contactes == null) {
                    Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_LONG).show()
                } else {
                    ContactesRepository.actualitza(contactes)
                    mostraLlista()

                    if (senseXarxa) {
                        txtAvis.setText(R.string.avis_dades_locals)
                        txtAvis.visibility = View.VISIBLE
                    }

                    demanaPermisNotificacions()
                }
            }
        }.start()
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Notificacions.mostra(this, ContactesRepository.llista.size)
            return
        }
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            Notificacions.mostra(this, ContactesRepository.llista.size)
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el denega, avisa'l amb
     * un Toast.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (concedit) {
                Notificacions.mostra(this, ContactesRepository.llista.size)
            } else {
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }
}
