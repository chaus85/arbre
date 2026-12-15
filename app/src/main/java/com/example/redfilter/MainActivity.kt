package com.example.redfilter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var redStrength = 1f
    private var dimLevel = 0.25f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val seekRed = findViewById<SeekBar>(R.id.seekRed)
        val seekDim = findViewById<See‘	…Èø¡H¹¥¹Í••­¥´¤(((€€€€€€€Í••­I•¹µ…à€ô€ÄÀÀ(€€€€€€€Í••­I•¹ÁÉ½É•ÍÌ€ô€ÄÀÀ((€€€€€€€Í•–DF–ÒæÖ‚ÒƒP¢6VY[Kœ›ÙÜ™\ÜÈHB‚ˆ”Ý\œÙ]ÛÛXÚÓ\Ý[™\ˆÂˆYˆ
TÙ][™ÜË˜Ø[‘˜]ÓÝ™\›^\Ê\ÊJHÂˆ˜[[[H[[
ˆÙ][™ÜËPÕSÓ—ÓPSQÑWÓÕ‘T“VWÔT“RTÔÒSÓ‹ˆ\šKœ\œÙJœXÚØYÙN‰XÚØYÙS˜[YHŠBˆ
BˆÝ\XÝ]š]J[[
BˆØ\Ý›XZÙU^
\ËXÝ]™H	ÐY™šXÚ\ˆ\‹Y\ÜÝ\È	Ø]]™\È\XØ][ÛœÉÈ‹Ø\Ý“S‘ÕÓÓ‘ÊKœÚÝÊ
BˆH[ÙHÂˆÝ\š[\”Ù\šXÙJ
BˆBˆB‚‚ˆ”ÝÜœÙ]ÛÛXÚÓ\Ý[™\ˆÂˆÝÜÙ\šXÙJ[[
\Ë™YÝ™\›^TÙ\šXÙNŽ˜Û\ÜËš˜]˜JJBˆB‚ˆÙYZÔ™YœÙ]Û”ÙYZÐ˜\Ú[™ÙS\Ý[™\ŠØš™XÝˆÙYZÐ˜\‹“Û”ÙYZÐ˜\Ú[™ÙS\Ý[™\ˆÂˆÝ™\œšYH[ˆÛ”›ÙÜ™\ÜÐÚ[™ÙY
ØŽˆÙYZÐ˜\Ë‹›ÙÜ™\ÜÎˆ[œ›ÛU\Ù\Žˆ›ÛÛX[ŠHÂˆ™YÝ™[™ÝH›ÙÜ™\ÜÈÈL‚ˆÙ[™\]J
BˆBˆÝ™\œšYH[ˆÛ”Ý\˜XÚÚ[™ÕÝXÚ
ØŽˆÙYZÐ˜\ÊHßBˆÝ™\œšYH[ˆÛ”ÝÜ˜XÚÚ[™ÕÝXÚ
ØŽˆÙYdBar>) {}
        })

        seekDim.setOnSee‘	…É¡…¹•1¥ÍÑ•¹•È¡½‰©•Ð€èM•–D&"äöå6VY˜\Ú[™ÙS\Ý[™\ˆÂˆÝ™\œšYH[ˆÛ”›ÙÜ™\ÜÐÚ[™ÙY
ØŽˆÙYZD&#òÂ&öw&W73¢–çBÂg&öÕW6W#¢&ööÆVâ’°¢F–ÔÆWfVÂÒ&öw&W72ò`¢6VæEWFFR‚¢Ð¢÷fW'&–FRgVâöå7F'EG&6¶–æuF÷V6‚‡6#¢6VV‘	…Èø¤íô(€€€€€€€€€€€½Ù•ÉÉ¥‘”™Õ¸½¹MÑ½ÁQÉ…­¥¹Q½Õ ¡ÍˆèM••¤Bar>) {}
        })
    }

    private fun startFilterService() {
        val intent = Intent(this, RedOverlayService::class.java).apply {
            putExtra(RedOverlayService.EXTRA_RED, redStrength)
            putExtra(RedOverlayService.EXTRA_DIM, dimLevel)
        }
        ContextCompat.startForegroundService(this, intent)
    }


    private fun sendUpdate() {
        if (!Settings.canDrawOverlays(this)) return
        val intent = Intent(this, RedOverlayService::class.java).apply {
            action = RedOverlayService.ACTION_UPDATE
            putExtra(RedOverlayService.EXTRA_RED, redStrength)
            putExtra(RedOverlayService.EXTRA_DIM, dimLevel)
        }
        startService(intent)
    }
}
