package com.hh.app.libbase.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.manager.IErrorManager
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import com.hh.app.libbase.local.SharedPrefHelper
import com.hh.app.libbase.respone.BaseApiResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var appErrorManager: IErrorManager

    @Inject
    lateinit var sharedPrefHelper: SharedPrefHelper

    val viewStateFlow = MutableSharedFlow<ViewState>(
        extraBufferCapacity = 2, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    open fun showProgress(progress: ProgressType?) {
        viewStateFlow.tryEmit(ViewState.Loading(progress ?: ProgressType.NoProgress))
    }

    open fun hideProgress() {
        viewStateFlow.tryEmit(ViewState.Idle)
    }

    fun handleError(throwable: Throwable, shouldNotify: Boolean = true): ViewState.Error {
        hideProgress()
        val error = appErrorManager.handleError(throwable).apply { this.showError = shouldNotify }

        if (shouldNotify) {
            viewStateFlow.tryEmit(error)
        }
        return error
    }

    protected fun <T> justSubscribeBase(
        flow: Flow<BaseApiResponse<T>>,
        progress: ProgressType = ProgressType.ProgressDialog,
        onApiError: ((ViewState.Error) -> Unit)? = null,
    ): Flow<BaseApiResponse<T>> {
        return flow.flowOn(Dispatchers.IO)
            .onStart { showProgress(progress) }
            .onCompletion { hideProgress() }
            .catch { throwable ->
                handleError(throwable).let {
                    onApiError?.invoke(it)
                }
            }
    }

    protected fun <T> justSubscribe(
        flow: Flow<T>,
        progress: ProgressType = ProgressType.ProgressDialog,
        onApiError: ((ViewState.Error) -> Unit)? = null,
    ): Flow<T> {
        return flow.flowOn(Dispatchers.IO)
            .onStart { showProgress(progress) }
            .onCompletion { hideProgress() }
            .catch { throwable ->
                handleError(throwable).let {
                    onApiError?.invoke(it)
                }
            }
    }

    protected fun <T> justSubscribe(
        source: Flow<BaseApiResponse<T>>,
        progressType: ProgressType? = ProgressType.NoProgress,
        onLoading: ((Boolean) -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ): Flow<T> {
        return source
            .flowOn(Dispatchers.IO)
            .onStart {
                onLoading?.invoke(true)
                showProgress(progressType)
            }
            .map { response ->
                if (response.statusCode == "Success") {
                    @Suppress("UNCHECKED_CAST")
                    (response.data ?: Any()) as T
                } else {
                    throw Exception(response.message.toString())
                }
            }
            .catch { throwable ->
                Timber.e(throwable, "justSubscribe failed")
                handleError(throwable)
                onError?.invoke(throwable.message.toString())

            }
            .onCompletion {
                hideProgress()
                onLoading?.invoke(false)
            }
    }

    suspend fun <T> justExecute(
        source: suspend () -> BaseApiResponse<T>,
        progressType: ProgressType? = ProgressType.NoProgress,
        onLoading: ((Boolean) -> Unit)? = null,
        onSuccess: (T) -> Unit,
        onError: ((String) -> Unit)? = null
    ) {
        try {
            onLoading?.invoke(true)
            showProgress(progressType)

            val response = withContext(Dispatchers.IO) {
                source()
            }

            if (response.statusCode == "Success") {
                @Suppress("UNCHECKED_CAST")
                onSuccess((response.data ?: Any()) as T)
            } else {
                throw Exception(response.message.toString())
            }

        } catch (throwable: Throwable) {
            handleError(throwable)
            onError?.invoke(throwable.message.toString())

        } finally {

            hideProgress()
            onLoading?.invoke(false)

        }
    }


    // this is for normal call API
    protected fun <T> justExecute(
        action: suspend () -> T,
        progressType: ProgressType? = ProgressType.NoProgress,
        onLoading: ((Boolean) -> Unit)? = null,
        onSuccess: (T) -> Unit,
        onError: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                onLoading?.invoke(true)
                showProgress(progressType)

                val result = withContext(Dispatchers.IO) {
                    action()
                }

                onSuccess(result)

            } catch (e: Throwable) {
                Timber.e(e, "justExecute failed")
                handleError(e)
                onError?.invoke(e.message.toString())
            } finally {
                hideProgress()
                onLoading?.invoke(false)
            }
        }
    }

    /*
    * ========================================
    * UTILITY FUNCTIONS FOR ASYNC OPERATIONS
    * ========================================
    *
    * This class provides 4 main patterns for handling async operations:
    *
    * 1. justExecute() - Returns Flow for chainable/reusable operations
    * 2. justExecuteUnit() - Returns Flow<Unit> for simple operations
    * 3. executeWithEvents() - Fire-and-forget with callbacks (no return value)
    * 4. executeWithCallback() - Fire-and-forget with callbacks (with return value)
    *
    * WHEN TO USE WHICH:
    *
    * Use justExecute/justExecuteUnit when:
    * - You need to chain operations (.map, .filter, .combine)
    * - Multiple subscribers need the same data
    * - You want to compose with other Flows
    * - You need lazy execution (only runs when collected)
    *
    * Use executeWithEvents/executeWithCallback when:
    * - Simple fire-and-forget operations
    * - You just need success/error callbacks
    * - One-time operations that don't need chaining
    * - Immediate execution is desired
    */

    /**
     * Create a Flow from suspend function with automatic error handling
     * Similar to justSubscribe but for suspend functions instead of API calls
     * Returns Flow that can be collected or chained with other operators
     *
     * @param action The suspend function to execute
     * @param showLoading Whether to show loading state (if implemented in subclass)
     * @return Flow<T> that emits the result or throws exception
     */
    protected fun <T> justExecute(
        action: suspend () -> T,
        showLoading: Boolean = false,
    ): Flow<T> {
        return flow {
            val result = action()
            emit(result)
        }
            .flowOn(Dispatchers.IO)
            .onStart {
                if (showLoading) onLoadingStart()
            }
            .onCompletion {
                if (showLoading) onLoadingEnd()
            }
            .catch { throwable ->
                throw throwable // Re-throw to allow caller to handle
            }
    }

    /**
     * Create a Flow for simple operations (no return value)
     * Perfect for database operations, file operations, etc.
     *
     * @param action The suspend function to execute
     * @param showLoading Whether to show loading state
     * @return Flow<Unit> that completes successfully or throws exception
     */
    protected fun justExecuteUnit(
        action: suspend () -> Unit,
        showLoading: Boolean = false,
    ): Flow<Unit> {
        return justExecute(action, showLoading)
    }

    /**
     * Execute a suspend function with simple success/error callbacks (no return value)
     * Perfect for simple operations where you just need immediate execution with callbacks
     * Use when: You want fire-and-forget behavior with callbacks
     *
     * @param action The suspend function to execute
     * @param onSuccess Callback when action completes successfully
     * @param onError Callback when action throws exception
     * @param showLoading Whether to show loading state
     */
    protected fun executeWithEvents(
        action: suspend () -> Unit,
        onSuccess: (() -> Unit)? = null,
        onError: (() -> Unit)? = null,
        showLoading: Boolean = false,
    ) {
        viewModelScope.launch {
            try {
                if (showLoading) onLoadingStart()

                withContext(Dispatchers.IO) {
                    action()
                }

                onSuccess?.invoke()
            } catch (e: Exception) {
                onError?.invoke()
            } finally {
                if (showLoading) onLoadingEnd()
            }
        }
    }

    /**
     * Execute a suspend function with typed callbacks (with return value)
     * Perfect for operations that return data and need immediate execution
     * Use when: You want fire-and-forget behavior with typed result callbacks
     *
     * @param action The suspend function to execute
     * @param onSuccess Callback when action completes successfully with result
     * @param onError Callback when action throws exception
     * @param showLoading Whether to show loading state
     */
    protected fun <T> executeWithCallback(
        action: suspend () -> T,
        onSuccess: ((T) -> Unit)? = null,
        onError: ((Exception) -> Unit)? = null,
        showLoading: Boolean = false,
    ) {
        viewModelScope.launch {
            try {
                if (showLoading) onLoadingStart()

                val result = withContext(Dispatchers.IO) {
                    action()
                }

                onSuccess?.invoke(result)
            } catch (e: Exception) {
                onError?.invoke(e)
            } finally {
                if (showLoading) onLoadingEnd()
            }
        }
    }

    /**
     * Execute multiple suspend functions in PARALLEL with loading state management
     * Perfect for bulk operations that can run concurrently (e.g., loading multiple file types)
     *
     * @param actions List of suspend functions to execute in parallel
     * @param onCompleteEvent Callback when all actions complete successfully
     * @param onErrorEvent Callback when any action fails (with error message)
     * @param loadingStateFlow Optional MutableStateFlow to manage loading state
     */
    protected fun executeBulkParallel(
        actions: List<suspend () -> Unit>,
        onCompleteEvent: () -> Unit = {},
        onErrorEvent: (String) -> Unit = {},
        loadingStateFlow: MutableStateFlow<Boolean>? = null,
    ) {
        viewModelScope.launch {
            try {
                loadingStateFlow?.value = true
                onLoadingStart()

                // ✅ PARALLEL execution using async + awaitAll
                withContext(Dispatchers.IO) {
                    actions.map { action ->
                        async { action() }
                    }.awaitAll()
                }

                onCompleteEvent()
            } catch (e: Exception) {
                onErrorEvent(e.message ?: "Unknown error occurred")
            } finally {
                loadingStateFlow?.value = false
                onLoadingEnd()
            }
        }
    }

    /**
     * Execute multiple suspend functions in PARALLEL and return results
     * Perfect for bulk operations that return data (e.g., loading multiple document types)
     *
     * @param actions List of suspend functions to execute in parallel
     * @param onSuccess Callback when all actions complete successfully with results
     * @param onError Callback when any action fails
     * @param loadingStateFlow Optional MutableStateFlow to manage loading state
     */
    protected fun <T> executeBulkParallelWithResults(
        actions: List<suspend () -> T>,
        onSuccess: ((List<T>) -> Unit)? = null,
        onError: ((Exception) -> Unit)? = null,
        loadingStateFlow: MutableStateFlow<Boolean>? = null,
    ) {
        viewModelScope.launch {
            try {
                loadingStateFlow?.value = true
                onLoadingStart()

                // ✅ PARALLEL execution with results
                val results = withContext(Dispatchers.IO) {
                    actions.map { action ->
                        async { action() }
                    }.awaitAll()
                }

                onSuccess?.invoke(results)
            } catch (e: Exception) {
                onError?.invoke(e)
            } finally {
                loadingStateFlow?.value = false
                onLoadingEnd()
            }
        }
    }

    /**
     * Execute multiple suspend functions SEQUENTIALLY (old behavior)
     * Use when operations must run in order or have dependencies
     *
     * @param actions List of suspend functions to execute sequentially
     * @param onCompleteEvent Callback when all actions complete successfully
     * @param onErrorEvent Callback when any action fails (with error message)
     * @param loadingStateFlow Optional MutableStateFlow to manage loading state
     */
    protected fun executeBulkSequential(
        actions: List<suspend () -> Unit>,
        onCompleteEvent: () -> Unit = {},
        onErrorEvent: (String) -> Unit = {},
        loadingStateFlow: MutableStateFlow<Boolean>? = null,
    ) {
        viewModelScope.launch {
            try {
                loadingStateFlow?.value = true
                onLoadingStart()

                // ✅ SEQUENTIAL execution (old behavior)
                actions.forEach { action ->
                    withContext(Dispatchers.IO) {
                        action()
                    }
                }

                onCompleteEvent()
            } catch (e: Exception) {
                onErrorEvent(e.message ?: "Unknown error occurred")
            } finally {
                loadingStateFlow?.value = false
                onLoadingEnd()
            }
        }
    }

    /**
     * Override in subclasses to implement loading state management
     */
    protected open fun onLoadingStart() {
        // Default implementation - subclasses can override
    }

    /**
     * Override in subclasses to implement loading state management
     */
    protected open fun onLoadingEnd() {
        // Default implementation - subclasses can override
    }

    fun getLocaleShare() =  sharedPrefHelper.getString(com.hh.app.libbase.common.Constant.KEY_SELECTED_LANGUAGE)
    fun setLocaleShare(languageCode: String) =  sharedPrefHelper.putShareString(com.hh.app.libbase.common.Constant.KEY_SELECTED_LANGUAGE,languageCode)

}
