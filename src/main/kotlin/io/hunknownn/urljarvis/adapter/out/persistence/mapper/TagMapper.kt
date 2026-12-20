package io.hunknownn.urljarvis.adapter.out.persistence.mapper

import io.hunknownn.urljarvis.adapter.out.persistence.entity.TagJpaEntity
import io.hunknownn.urljarvis.domain.url.Tag

object TagMapper {
    fun toDomain(entity: TagJpaEntity): Tag = Tag(
        id = entity.id,
        userId = entity.userId,
        name = entity.name,
        color = entity.color,
        createdAt = entity.createdAt
    )

    fun toEntity(domain: Tag): TagJpaEntity = TagJpaEntity(
        id = domain.id,
        userId = domain.userId,
        name = domain.name,
        color = domain.color,
        createdAt = domain.createdAt
    )
}
