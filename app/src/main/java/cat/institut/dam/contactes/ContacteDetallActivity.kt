package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
        private const val REQUEST_FOTO = 200
    }

    private val filPrincipal = Handler(Looper.getMainLooper())
    private lateinit var ivFoto: ImageView
    private lateinit var contacte: Contacte

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val trobat = ContactesRepository.contacte(id)
        if (trobat == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        contacte = trobat

        ivFoto = findViewById(R.id.ivFoto)
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvEmail).text = contacte.email
        findViewById<TextView>(R.id.tvTelefon).text = contacte.telefon
        findViewById<TextView>(R.id.tvAdreca).text = contacte.adreçaCompleta
        findViewById<TextView>(R.id.tvWeb).text = contacte.web

        val chkFavorit = findViewById<CheckBox>(R.id.chkFavorit)
        chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorit.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }

        val foto = ContactesRepository.foto(contacte.id)
        if (foto != null) {
            ivFoto.setImageURI(foto)
        } else {
            carregaAvatar()
        }

        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}")))
        }

        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }

        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val mapa = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:${contacte.latitud},${contacte.longitud}" +
                    "?q=${contacte.latitud},${contacte.longitud}($etiqueta)")
            )
            obre(mapa)
        }

        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            var web = contacte.web
            if (!web.startsWith("http")) web = "https://$web"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }

        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val alarma = Intent(AlarmClock.ACTION_SET_ALARM)
            alarma.putExtra(AlarmClock.EXTRA_HOUR, 9)
            alarma.putExtra(AlarmClock.EXTRA_MINUTES, 0)
            alarma.putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            obre(alarma)
        }

        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
            val galeria = Intent(Intent.ACTION_OPEN_DOCUMENT)
            galeria.addCategory(Intent.CATEGORY_OPENABLE)
            galeria.type = "image/*"
            galeria.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
            try {
                startActivityForResult(galeria, REQUEST_FOTO)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun carregaAvatar() {
        // la imagen se descarga en otro hilo y luego se pone en el principal
        Thread {
            val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
            filPrincipal.post {
                if (bitmap != null) {
                    ivFoto.setImageBitmap(bitmap)
                }
            }
        }.start()
    }

    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
        }
        ContactesRepository.desaFoto(contacte.id, uri)
        ivFoto.setImageURI(uri)
    }
}
