package com.hanmi.common.utils

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flattenConcat
import kotlinx.coroutines.flow.map


@OptIn(ExperimentalCoroutinesApi::class)
 fun <T, R> Flow<T>.pipe(transform: suspend (value: T) -> Flow<R>): Flow<R> =
    map(transform).flattenConcat()


