package com.rezalaki.cleanmvi.util

import jakarta.inject.Qualifier



@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DispatcherIO

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DispatcherMain
