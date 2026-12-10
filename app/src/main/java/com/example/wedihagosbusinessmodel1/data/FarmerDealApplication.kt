package com.example.wedihagosbusinessmodel1.data

import android.app.Application

class FarmerDealApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.provide(this)
    }
}

