package com.example.uvadvice

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.MalformedURLException
import java.net.URL
import java.util.Locale
import javax.net.ssl.HttpsURLConnection


class UVLight : Activity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private final var FINE_PERMISSION_CODE:Int = 1;
    var lastLocation: Location? = null;

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)
        setContentView(R.layout.activity_uv_homescreen)
        val submitButton: Button = findViewById(R.id.uv_advice_button)
        submitButton.setOnClickListener {
            val text = findViewById<View>(R.id.zipcode) as EditText
            val value = text.text.toString()
            var uvLevel = getUVIndexByZip(value)
            val detailIntent = Intent(this@UVLight, Details::class.java)
            detailIntent.putExtra("uv_level", uvLevel)
            startActivity(detailIntent);
        };

        val gpsButton: Button = findViewById(R.id.uv_advice_button_gps)
        gpsButton.setOnClickListener {
            var uvLevel = getUVIndexByZip(getZipCodeFromLocation(lastLocation).toString())
            val detailIntent = Intent(this@UVLight, Details::class.java)
            detailIntent.putExtra("uv_level", uvLevel)
            startActivity(detailIntent);
        };


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        getLastKnownLocation()
    }
    private fun getUVIndexByZip(value: String): String? {
        val url: String = "https://data.epa.gov/efservice/getEnvirofactsUVDaily/ZIP/"+value+"/JSON"
        var json: String = "";
        val gfgThread = Thread {
            json = execute(url);
        }
        gfgThread.start();
        while (json.equals("")){
            Thread.sleep(1000);
        }
        System.out.println("json="+json)
        return json.substring(json.indexOf("UV_INDEX")+11, json.indexOf("UV_ALERT")-3)

    }
    private fun getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                FINE_PERMISSION_CODE
            )
            return
        }
        var task: Task<Location> = fusedLocationClient.getLastLocation();

        task.addOnSuccessListener {location : Location? ->
            if (location != null) {
                lastLocation = location
//                findViewById<TextView?>(R.id.recommendation).setText(getZipCodeFromLocation(lastLocation).toString()+"||"+getUVIndexByZip(getZipCodeFromLocation(lastLocation).toString()))
            };
        }
    }
    private fun getZipCodeFromLocation(location: Location?): String? {
        if (location != null){
            val addr = getAddressFromLocation(location)
            return if (addr.postalCode == null) "" else addr.postalCode
        } else {
            return ""
        }
    }

    private fun getAddressFromLocation(location: Location): Address {
        val geocoder = Geocoder(this)
        var address = Address(Locale.getDefault())
        try {
            val addr = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1)
            if (addr!!.size > 0) {
                address = addr[0]
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return address
    }
    protected fun execute(vararg urls: String): String {
        var connection: HttpsURLConnection? = null
        try {
            val url = URL(urls[0])
            connection = url.openConnection() as HttpsURLConnection
            connection.connect()
            val response = StringBuilder()
            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            var retStr: String?
            while (reader.readLine().also { retStr = it } != null) {
                response.append(retStr)
            }

            reader.close()
            return response.toString()
        } catch (e: MalformedURLException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            connection!!.disconnect()
        }
        return ""
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE){
            if (grantResults.size > 0 && grantResults.get(0) == PackageManager.PERMISSION_GRANTED){
                getLastKnownLocation()
            }
        }
    }

}