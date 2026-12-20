package io.hunknownn.urljarvis.adapter.out.persistence.repository

import io.hunknownn.urljarvis.adapter.out.persistence.entity.TagJpaEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TagJpaRepository : JpaRepository<TagJpaEntity, Long> {
    fun findByIdAndUserId(id: Long, userId: Long): TagJpaEntity?
    fun findByUserIdAndName(userId: Long, name: String): TagJpaEntity?
    fun findByUserIdAndNameIn(userId: Long, names: Collection<String>): List<TagJpaEntity>
}
