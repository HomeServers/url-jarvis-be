package io.hunknownn.urljarvis.application.service

import io.hunknownn.urljarvis.adapter.out.persistence.entity.TagJpaEntity
import io.hunknownn.urljarvis.adapter.out.persistence.repository.TagJpaRepository
import io.hunknownn.urljarvis.adapter.out.persistence.repository.UrlJpaRepository
import io.hunknownn.urljarvis.adapter.`in`.web.exception.UrlNotFoundException
import io.hunknownn.urljarvis.application.port.`in`.ManageTagUseCase
import io.hunknownn.urljarvis.application.port.out.persistence.TagRepository
import io.hunknownn.urljarvis.domain.tag.Tag
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TagService(
    private val tagRepository: TagRepository,
    private val tagJpaRepository: TagJpaRepository,
    private val urlJpaRepository: UrlJpaRepository,
) : ManageTagUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun getTags(userId: Long): List<Tag> =
        tagRepository.findTagsWithUrlCount(userId)

    @Transactional
    override fun addTagsToUrl(userId: Long, urlId: Long, tagNames: List<String>): List<Tag> {
        val urlEntity = urlJpaRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)

        for (name in tagNames) {
            val trimmed = name.trim().lowercase()
            if (trimmed.isBlank()) continue

            val tagEntity = tagJpaRepository.findByUserIdAndName(userId, trimmed)
                ?: tagJpaRepository.save(TagJpaEntity(userId = userId, name = trimmed))

            if (urlEntity.tags.none { it.id == tagEntity.id }) {
                urlEntity.tags.add(tagEntity)
            }
        }

        val saved = urlJpaRepository.save(urlEntity)
        log.info("태그 추가: urlId={}, tags={}", urlId, tagNames)

        return saved.tags.map { Tag(id = it.id, userId = it.userId, name = it.name, color = it.color) }
    }

    @Transactional
    override fun removeTagFromUrl(userId: Long, urlId: Long, tagId: Long): List<Tag> {
        val urlEntity = urlJpaRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)

        urlEntity.tags.removeIf { it.id == tagId }
        val saved = urlJpaRepository.save(urlEntity)
        log.info("태그 제거: urlId={}, tagId={}", urlId, tagId)

        return saved.tags.map { Tag(id = it.id, userId = it.userId, name = it.name, color = it.color) }
    }
}
