package com.onestep.interviewapp.data.mapper

import com.onestep.interviewapp.data.local.entity.OwnerEntity
import com.onestep.interviewapp.data.local.entity.RepositoryEntity
import com.onestep.interviewapp.data.remote.dto.OwnerDto
import com.onestep.interviewapp.data.remote.dto.RepositoryDto
import com.onestep.interviewapp.domain.model.Owner
import com.onestep.interviewapp.domain.model.Repository

class RepositoryMapper {

    // DTO to Entity
    fun toEntity(dto: RepositoryDto, cachedAt: Long): RepositoryEntity {
        return RepositoryEntity(
            id = dto.id,
            name = dto.name,
            fullName = dto.fullName,
            description = dto.description,
            stars = dto.stars,
            forks = dto.forks,
            openIssues = dto.openIssues,
            language = dto.language,
            updatedAt = dto.updatedAt,
            owner = OwnerEntity(
                login = dto.owner.login,
                avatarUrl = dto.owner.avatarUrl
            ),
            cachedAt = cachedAt
        )
    }

    fun toEntityList(dtos: List<RepositoryDto>, cachedAt: Long): List<RepositoryEntity> {
        return dtos.map { toEntity(it, cachedAt) }
    }

    // Entity to Domain
    fun toDomain(entity: RepositoryEntity): Repository {
        return Repository(
            id = entity.id,
            name = entity.name,
            fullName = entity.fullName,
            description = entity.description,
            stars = entity.stars,
            forks = entity.forks,
            openIssues = entity.openIssues,
            language = entity.language,
            updatedAt = entity.updatedAt,
            owner = Owner(
                login = entity.owner.login,
                avatarUrl = entity.owner.avatarUrl
            )
        )
    }

    fun toDomainList(entities: List<RepositoryEntity>): List<Repository> {
        return entities.map { toDomain(it) }
    }

    // DTO to Domain (for direct mapping)
    fun toDomain(dto: RepositoryDto): Repository {
        return Repository(
            id = dto.id,
            name = dto.name,
            fullName = dto.fullName,
            description = dto.description,
            stars = dto.stars,
            forks = dto.forks,
            openIssues = dto.openIssues,
            language = dto.language,
            updatedAt = dto.updatedAt,
            owner = Owner(
                login = dto.owner.login,
                avatarUrl = dto.owner.avatarUrl
            )
        )
    }
}
