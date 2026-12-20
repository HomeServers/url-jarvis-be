package io.hunknownn.urljarvis.adapter.out.persistence.repository

import io.hunknownn.urljarvis.adapter.out.persistence.entity.UrlJpaEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface UrlJpaRepository : JpaRepository<UrlJpaEntity, Long> {
    fun findByUserId(userId: Long, pageable: Pageable): Page<UrlJpaEntity>
    fun findByIdAndUserId(id: Long, userId: Long): UrlJpaEntity?
    fun findByUserIdAndUrl(userId: Long, url: String): UrlJpaEntity?

    @Query(
        value = """
            SELECT * FROM urls u
            WHERE u.user_id = :userId
              AND (
                SELECT COUNT(DISTINCT t.name)
                FROM url_tags ut JOIN tags t ON t.id = ut.tag_id
                WHERE ut.url_id = u.id AND t.name IN (:tagNames)
              ) = :tagCount
            ORDER BY u.created_at DESC
        """,
        countQuery = """
            SELECT COUNT(*) FROM urls u
            WHERE u.user_id = :userId
              AND (
                SELECT COUNT(DISTINCT t.name)
                FROM url_tags ut JOIN tags t ON t.id = ut.tag_id
                WHERE ut.url_id = u.id AND t.name IN (:tagNames)
              ) = :tagCount
        """,
        nativeQuery = true,
    )
    fun findByUserIdAndTagNames(
        userId: Long,
        tagNames: Collection<String>,
        tagCount: Long,
        pageable: Pageable,
    ): Page<UrlJpaEntity>

    @Modifying
    @Query("UPDATE UrlJpaEntity u SET u.status = :status, u.failReason = :failReason, u.updatedAt = CURRENT_TIMESTAMP WHERE u.id = :id")
    fun updateStatus(id: Long, status: io.hunknownn.urljarvis.domain.url.CrawlStatus, failReason: String? = null)
}
