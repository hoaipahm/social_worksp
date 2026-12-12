package app.hopnhat

import android.app.Application
import app.hopnhat.database.WorkspaceDatabase
import app.hopnhat.database.WorkspaceRepository
import app.hopnhat.ui.AppearanceStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HopNhatApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var repository: WorkspaceRepository
        private set
    lateinit var appearanceStore: AppearanceStore
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WorkspaceRepository(WorkspaceDatabase.create(this, BuildConfig.IS_DEMO))
        appearanceStore = AppearanceStore(this, scope)
        scope.launch {
            try { initializeFlavor(this@HopNhatApplication, repository) }
            catch (exception: kotlinx.coroutines.CancellationException) { throw exception }
            catch (_: Exception) { repository.reportStorageFailure() }
        }
    }
}
