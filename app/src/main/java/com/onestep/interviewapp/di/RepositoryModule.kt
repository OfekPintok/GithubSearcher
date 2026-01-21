package com.onestep.interviewapp.di

import com.onestep.interviewapp.data.mapper.RepositoryMapper
import com.onestep.interviewapp.data.repository.GitHubRepository
import com.onestep.interviewapp.data.repository.GitHubRepositoryImpl
import com.onestep.interviewapp.ui.details.DetailsViewModel
import com.onestep.interviewapp.ui.search.SearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {

    // Mapper (Singleton - lightweight, no state)
    single { RepositoryMapper() }

    // Repository (Singleton - safe for concurrent access)
    single<GitHubRepository> {
        GitHubRepositoryImpl(
            apiClient = get(),
            repositoryDao = get(),
            starredDao = get(),
            mapper = get()
        )
    }

    // ViewModels
    viewModel { SearchViewModel(get()) }
    viewModel { DetailsViewModel(get(), get()) }
}
