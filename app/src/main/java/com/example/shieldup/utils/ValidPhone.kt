package com.example.shieldup.utils

import com.google.i18n.phonenumbers.PhoneNumberUtil

fun isValidPhone(countryCode: String, phone: String): Boolean {
    return try {
        val util = PhoneNumberUtil.getInstance()

        // نحذف +
        val code = countryCode.replace("+", "").toInt()

        // يجيب Region تلقائي
        val region = util.getRegionCodeForCountryCode(code)

        val number = util.parse(phone, region)
        util.isValidNumber(number)

    } catch (e: Exception) {
        false
    }
}