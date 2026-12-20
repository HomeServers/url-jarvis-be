package io.hunknownn.urljarvis.adapter.out.persistence.repository

import io.hunknownn.urljarvis.adapter.out.persistence.entity.TagJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface TagJpaRepository : JpaRepository<TagJpaEntity, Long> {
    fun findByUserId(userId: Long): List<TagJpaEntity>
    fun findByUserIdAndName(userId: Long, name: String): TagJpaEntity?
    fun findByIdAndUserId(id: Long, userId: Long): TagJpaEntity?

    @Query(
        value = """
            SELECT t.id as id, t.user_id as userId, t.name as name, t.color as color,
                   COUNT(ut.url_id) as urlCount
            FROM tags t
            LEFT JOIN url_tags ut ON t.id = ut.tag_id
            WHERE t.user_id = :userId
            GROUP BY t.id
            ORDER BY COUNT(ut.url_id) DESC, t.name ASC
        """,
        nativeQuery = true,
    )
    fun findTagsWithUrlCount(userId: Long): List<TagWithCount>
}

interface TagWithCount {
    val id: Long
    val userId: Long
    val name: String
    val color: String?
    val urlCount: Long
}
