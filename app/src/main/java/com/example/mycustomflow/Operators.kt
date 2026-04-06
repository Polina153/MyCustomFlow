package com.example.mycustomflow

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

fun Flow<Number>.averageOfLastThree(): Flow<Double> = flow {
    val numbers = mutableListOf<Double>()
    collect {
        if (numbers.size >= 3) {
            numbers.removeAt(0)
        }
        numbers.add(it.toDouble())
        if (numbers.size > 2) {
            emit(numbers.average())
        }
    }
}


fun Flow<String>.connectStrings(): Flow<String> = flow {
    var finalString = ""
    collect {
        finalString += it
        emit(finalString)
    }
}

fun <T> Flow<T>.concatWith(vararg flows: Flow<T>): Flow<T> = flow {
    emitAll(this@concatWith)
    flows.forEach {
        emitAll(it)
    }
}

operator fun <T> Flow<T>.plus(other: Flow<T>): Flow<T> = flow {
    emitAll(this@plus)
    emitAll(other)
}

fun <T, R> Flow<T>.mapIndexed(transform: suspend (index: Int, value: T) -> R): Flow<R>
        = flow {
    collectIndexed { index, value ->
        return@collectIndexed emit(transform(index, value))
    }
}

fun <T> Flow<T>.skipUntil(notifier: Flow<Any?>): Flow<T> = flow {
    coroutineScope {
        val shouldEmit = AtomicBoolean(false)
        launch {
            notifier.take(1).collect()
            shouldEmit.set(true)
        }
        collect {
            if (shouldEmit.get()) {
                emit(it)
            }
        }
    }
}

//TODO check