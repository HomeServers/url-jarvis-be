package io.hunknownn.urljarvis.application.service

import io.hunknownn.urljarvis.adapter.`in`.web.exception.TagDuplicateException
import io.hunknownn.urljarvis.adapter.`in`.web.exception.TagNotFoundException
import io.hunknownn.urljarvis.adapter.`in`.web.exception.UrlNotFoundException
import io.hunknownn.urljarvis.application.port.`in`.ManageTagUseCase
import io.hunknownn.urljarvis.application.port.out.persistence.TagRepository
import io.hunknownn.urljarvis.application.port.out.persistence.UrlRepository
import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.TagWithCount
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 태그 관리 유스케이스.
 *
 * 태그 이름은 [Tag.normalizeName]으로 정규화되며, 같은 사용자 안에서 중복되지 않는다.
 * URL에 태그를 달 때 존재하지 않는 이름이면 태그를 자동으로 생성한다(get-or-create).
 */
@Service
class TagService(
    private val tagRepository: TagRepository,
    private val urlRepository: UrlRepository
) : ManageTagUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun getTags(userId: Long): List<TagWithCount> =
        tagRepository.findAllByUserIdWithCount(userId)

    override fun getUrlTags(userId: Long, urlId: Long): List<Tag> {
        requireUrlOwnership(userId, urlId)
        return tagRepository.findTagsByUrlId(urlId)
    }

    override fun getTagsByUrlIds(urlIds: Collection<Long>): Map<Long, List<Tag>> =
        tagRepository.findTagsByUrlIds(urlIds)

    @Transactional
    override fun createTag(userId: Long, name: String, color: String?): Tag {
        val normalized = Tag.normalizeName(name)
        tagRepository.findByUserIdAndName(userId, normalized)?.let {
            throw TagDuplicateException(normalized)
        }
        return tagRepository.save(Tag(userId = userId, name = normalized, color = color))
    }

    @Transactional
    override fun updateTag(userId: Long, tagId: Long, name: String?, color: String?): Tag {
        val tag = tagRepository.findByIdAndUserId(tagId, userId) ?: throw TagNotFoundException(tagId)

        val newName = name?.let { Tag.normalizeName(it) } ?: tag.name
        if (newName != tag.name) {
            tagRepository.findByUserIdAndName(userId, newName)?.let {
                throw TagDuplicateException(newName)
            }
        }

        val updated = tagRepository.save(tag.copy(name = newName, color = color ?: tag.color))
        log.info("태그 수정: id={}, name={}", updated.id, updated.name)
        return updated
    }

    @Transactional
    override fun deleteTag(userId: Long, tagId: Long) {
        val tag = tagRepository.findByIdAndUserId(tagId, userId) ?: throw TagNotFoundException(tagId)
        tagRepository.deleteById(tag.id)
        log.info("태그 삭제: id={}, name={}", tag.id, tag.name)
    }

    @Transactional
    override fun setUrlTags(userId: Long, urlId: Long, tagNames: List<String>): List<Tag> {
        requireUrlOwnership(userId, urlId)
        val tags = getOrCreateTags(userId, tagNames)
        tagRepository.replaceUrlTags(urlId, tags.map { it.id })
        log.info("URL 태그 교체: urlId={}, tags={}", urlId, tags.map { it.name })
        return tags.sortedBy { it.name }
    }

    @Transactional
    override fun addUrlTags(userId: Long, urlId: Long, tagNames: List<String>): List<Tag> {
        requireUrlOwnership(userId, urlId)
        val tags = getOrCreateTags(userId, tagNames)
        tags.forEach { tagRepository.attach(urlId, it.id) }
        log.info("URL 태그 추가: urlId={}, tags={}", urlId, tags.map { it.name })
        return tagRepository.findTagsByUrlId(urlId)
    }

    @Transactional
    override fun removeUrlTag(userId: Long, urlId: Long, tagId: Long): List<Tag> {
        requireUrlOwnership(userId, urlId)
        val tag = tagRepository.findByIdAndUserId(tagId, userId) ?: throw TagNotFoundException(tagId)
        tagRepository.detach(urlId, tag.id)
        log.info("URL 태그 해제: urlId={}, tag={}", urlId, tag.name)
        return tagRepository.findTagsByUrlId(urlId)
    }

    /** 이름 목록을 정규화하여 태그를 조회하고, 없는 것은 생성한다. */
    private fun getOrCreateTags(userId: Long, tagNames: List<String>): List<Tag> {
        val normalized = tagNames.map { Tag.normalizeName(it) }.distinct()
        if (normalized.isEmpty()) return emptyList()

        val existingByName = tagRepository.findByUserIdAndNames(userId, normalized)
            .associateBy { it.name }

        return normalized.map { name ->
            existingByName[name] ?: tagRepository.save(Tag(userId = userId, name = name))
        }
    }

    private fun requireUrlOwnership(userId: Long, urlId: Long) {
        urlRepository.findByIdAndUserId(urlId, userId) ?: throw UrlNotFoundException(urlId)
    }
}
