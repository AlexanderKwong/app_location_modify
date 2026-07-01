package com.example.locationchanger.util

import android.content.Context
import com.example.locationchanger.domain.model.Province
import javax.inject.Inject

class JsonLoader @Inject constructor() {
    
    fun loadAdministrativeRegions(context: Context): List<Province> {
        return JsonUtils.loadAdministrativeRegions(context)
    }
}