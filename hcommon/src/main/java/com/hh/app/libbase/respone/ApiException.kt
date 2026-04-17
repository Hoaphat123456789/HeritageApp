package com.hh.app.libbase.respone

class ApiException(message: String, val code: Int? = null): Exception(message)
