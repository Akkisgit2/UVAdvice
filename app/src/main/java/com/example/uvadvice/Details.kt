package com.example.uvadvice

import android.app.Activity
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.core.content.ContextCompat


class Details : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_uv_result)
        var root = findViewById<View>(R.id.uv_result)
        val extras = intent.extras
        if (extras != null) {
            val value = extras.getString("uv_level")
            if (value != null) {
                root.background = getDrawableLocal(value.toInt())
            }
        }

        val tryAgain: Button = findViewById(R.id.uv_advice_try_again)

        tryAgain.setOnClickListener {
            val i = Intent(this@Details, UVLight::class.java)
            startActivity(i);
        };
        }

    //Need to find a better way
    private fun getDrawableLocal(id: Int): Drawable {
        when (id){
            0 -> return applicationContext.getResources().getDrawable(R.drawable.uv0)
            1 -> return applicationContext.getResources().getDrawable(R.drawable.uv1)
            2 -> return applicationContext.getResources().getDrawable(R.drawable.uv2)
            3 -> return applicationContext.getResources().getDrawable(R.drawable.uv3)
            4 -> return applicationContext.getResources().getDrawable(R.drawable.uv4)
            5 -> return applicationContext.getResources().getDrawable(R.drawable.uv5)
            6 -> return applicationContext.getResources().getDrawable(R.drawable.uv6)
            7 -> return applicationContext.getResources().getDrawable(R.drawable.uv7)
            8 -> return applicationContext.getResources().getDrawable(R.drawable.uv8)
            9 -> return applicationContext.getResources().getDrawable(R.drawable.uv9)
            10 -> return applicationContext.getResources().getDrawable(R.drawable.uv10)

        }
        return applicationContext.getResources().getDrawable(R.drawable.uv10)
    }
}