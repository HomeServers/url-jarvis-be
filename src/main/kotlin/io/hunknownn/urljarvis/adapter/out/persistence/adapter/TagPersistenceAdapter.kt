package io.hunknownn.urljarvis.adapter.out.persistence.adapter

import io.hunknownn.urljarvis.adapter.out.persistence.entity.TagJpaEntity
import io.hunknownn.urljarvis.adapter.out.persistence.repository.TagJpaRepository
import io.hunknownn.urljarvis.application.port.out.persistence.TagRepository
import io.hunknownn.urljarvis.domain.tag.Tag
import org.springframework.stereotype.Component

@Component
class TagPersistenceAdapter(
    private val tagJpaRepository: TagJpaRepository,
) : TagRepository {

    override fun findByUserId(userId: Long): List<Tag> =
        tagJpaRepository.findByUserId(userId).map { it.toDomain() }

    override fun findTagsWithUrlCount(userId: Long): List<Tag> =
        tagJpaRepository.findTagsWithUrlCount(userId).map {
            Tag(
                id = it.id,
                userId = it.userId,
                name = it.name,
                color = it.color,
                urlCount = it.urlCount.toInt(),
            )
        }

    override fun findByUserIdAndName(userId: Long, name: String): Tag? =
        tagJpaRepository.findByUserIdAndName(userId, name)?.toDomain()

    override fun findByIdAndUserId(id: Long, userId: Long): Tag? =
        tagJpaRepository.findByIdAndUserId(id, userId)?.toDomain()

    override fun save(tag: Tag): Tag {
        val entity = TagJpaEntity(
            id = tag.id,
            userId = tag.userId,
            name = tag.name,
            color = tag.color,
        )
        return tagJpaRepository.save(entity).toDomain()
    }

    private fun TagJpaEntity.toDomain() = Tag(
        id = id,
        userId = userId,
        name = name,
        color = color,
    )
}
