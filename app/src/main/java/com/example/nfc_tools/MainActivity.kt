package com.example.nfc_tools

import android.app.PendingIntent
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.nfc.tech.NfcA
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.view.Menu
import android.view.MenuItem
import com.example.nfc_tools.databinding.ActivityMainBinding
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private var nfcAdapter: NfcAdapter? = null
    private lateinit var pendingIntent: PendingIntent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navController = findNavController(R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_MUTABLE
        )
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        if (tag == null) {
            // no tag present; ignore or log
            return
        }

        val tagId = tag.id.toHexString()

        // Collect extended properties (ATQA, SAK, ATS/historical bytes, tech list)
        try {
            val props = JSONObject()
            props.put("id", tagId)
            val techNames = tag.techList?.map { it.substringAfterLast('.') } ?: emptyList()
            props.put("techList", JSONArray(techNames))

            // NfcA -> ATQA, SAK
            try {
                val nfcA = NfcA.get(tag)
                if (nfcA != null) {
                    val atqaBytes = try { nfcA.atqa } catch (e: Exception) { null }
                    if (atqaBytes != null) props.put("NfcA_atqa", atqaBytes.toHexString())
                    try { props.put("NfcA_sak", nfcA.sak) } catch (_: Exception) {}
                }
            } catch (_: Exception) { }

            // IsoDep -> historical bytes (ATS)
            try {
                val iso = IsoDep.get(tag)
                if (iso != null) {
                    val hist = try { iso.historicalBytes } catch (e: Exception) { null }
                    if (hist != null) props.put("IsoDep_historicalBytes", hist.toHexString())
                    val hi = try { iso.hiLayerResponse } catch (e: Exception) { null }
                    if (hi != null) props.put("IsoDep_hiLayerResponse", hi.toHexString())
                }
            } catch (_: Exception) { }

            // Persist properties JSON (non-blocking)
            val propsJson = props.toString()
            val dao = (application as NfcToolsApplication).database.nfcTagPropertiesDao()
            lifecycleScope.launch {
                dao.insert(com.example.nfc_tools.data.NfcTagProperties(tagId = tagId, propertiesJson = propsJson))
            }
        } catch (e: Exception) {
            // ignore property-collection errors
        }

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        val firstFragment = navHostFragment?.childFragmentManager?.fragments?.get(0) as? FirstFragment
        if (firstFragment == null) {
            // fragment not available (app not fully resumed) — ignore gracefully
            return
        }

        firstFragment.showSaveTagDialog(tagId)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    // Extension function to convert byte array to hex string
    fun ByteArray.toHexString(): String {
        return this.joinToString("") { "_" + String.format("%02X", it) }
    }
}