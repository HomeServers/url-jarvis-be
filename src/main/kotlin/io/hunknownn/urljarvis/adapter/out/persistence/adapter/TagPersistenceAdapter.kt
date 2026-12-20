package io.hunknownn.urljarvis.adapter.out.persistence.adapter

import io.hunknownn.urljarvis.adapter.out.persistence.mapper.TagMapper
import io.hunknownn.urljarvis.adapter.out.persistence.repository.TagJpaRepository
import io.hunknownn.urljarvis.application.port.out.persistence.TagRepository
import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.TagWithCount
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/**
 * tags 테이블은 단순 CRUD라 JPA로, url_tags 조인/집계는 JdbcTemplate + native SQL로 처리한다.
 * (url_tags는 복합 PK만 가진 연결 테이블이라 엔티티로 만들 이득이 없다)
 */
@Component
class TagPersistenceAdapter(
    private val tagJpaRepository: TagJpaRepository,
    private val jdbcTemplate: JdbcTemplate
) : TagRepository {

    private val tagRowMapper = RowMapper { rs, _ ->
        Tag(
            id = rs.getLong("id"),
            userId = rs.getLong("user_id"),
            name = rs.getString("name"),
            color = rs.getString("color"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime()
        )
    }

    override fun save(tag: Tag): Tag =
        TagMapper.toDomain(tagJpaRepository.save(TagMapper.toEntity(tag)))

    override fun findByIdAndUserId(id: Long, userId: Long): Tag? =
        tagJpaRepository.findByIdAndUserId(id, userId)?.let { TagMapper.toDomain(it) }

    override fun findByUserIdAndName(userId: Long, name: String): Tag? =
        tagJpaRepository.findByUserIdAndName(userId, name)?.let { TagMapper.toDomain(it) }

    override fun findByUserIdAndNames(userId: Long, names: Collection<String>): List<Tag> {
        if (names.isEmpty()) return emptyList()
        return tagJpaRepository.findByUserIdAndNameIn(userId, names).map { TagMapper.toDomain(it) }
    }

    override fun findAllByUserIdWithCount(userId: Long): List<TagWithCount> {
        val sql = """
            SELECT t.id, t.user_id, t.name, t.color, t.created_at,
                   COUNT(ut.url_id) AS url_count
            FROM tags t
            LEFT JOIN url_tags ut ON ut.tag_id = t.id
            WHERE t.user_id = ?
            GROUP BY t.id
            ORDER BY url_count DESC, t.name ASC
        """.trimIndent()

        return jdbcTemplate.query(sql, { rs, rowNum ->
            TagWithCount(
                tag = tagRowMapper.mapRow(rs, rowNum)!!,
                urlCount = rs.getLong("url_count")
            )
        }, userId)
    }

    override fun deleteById(id: Long) = tagJpaRepository.deleteById(id)

    override fun findTagsByUrlId(urlId: Long): List<Tag> {
        val sql = """
            SELECT t.id, t.user_id, t.name, t.color, t.created_at
            FROM url_tags ut
            JOIN tags t ON t.id = ut.tag_id
            WHERE ut.url_id = ?
            ORDER BY t.name ASC
        """.trimIndent()
        return jdbcTemplate.query(sql, tagRowMapper, urlId)
    }

    override fun findTagsByUrlIds(urlIds: Collection<Long>): Map<Long, List<Tag>> {
        if (urlIds.isEmpty()) return emptyMap()

        val placeholders = urlIds.joinToString(",") { "?" }
        val sql = """
            SELECT ut.url_id, t.id, t.user_id, t.name, t.color, t.created_at
            FROM url_tags ut
            JOIN tags t ON t.id = ut.tag_id
            WHERE ut.url_id IN ($placeholders)
            ORDER BY t.name ASC
        """.trimIndent()

        val rows = jdbcTemplate.query(sql, { rs, rowNum ->
            rs.getLong("url_id") to tagRowMapper.mapRow(rs, rowNum)!!
        }, *urlIds.toTypedArray())

        return rows.groupBy({ it.first }, { it.second })
    }

    override fun findUrlIdsHavingAllTags(userId: Long, tagNames: Collection<String>): List<Long> {
        if (tagNames.isEmpty()) return emptyList()

        val distinctNames = tagNames.distinct()
        val placeholders = distinctNames.joinToString(",") { "?" }
        val sql = """
            SELECT ut.url_id
            FROM url_tags ut
            JOIN tags t ON t.id = ut.tag_id
            JOIN urls u ON u.id = ut.url_id
            WHERE u.user_id = ? AND t.user_id = ? AND t.name IN ($placeholders)
            GROUP BY ut.url_id
            HAVING COUNT(DISTINCT t.id) = ?
        """.trimIndent()

        val params = buildList {
            add(userId)
            add(userId)
            addAll(distinctNames)
            add(distinctNames.size.toLong())
        }
        return jdbcTemplate.query(sql, { rs, _ -> rs.getLong("url_id") }, *params.toTypedArray())
    }

    @Transactional
    override fun attach(urlId: Long, tagId: Long) {
        jdbcTemplate.update(
            "INSERT INTO url_tags (url_id, tag_id, created_at) VALUES (?, ?, NOW()) ON CONFLICT DO NOTHING",
            urlId, tagId
        )
    }

    @Transactional
    override fun detach(urlId: Long, tagId: Long) {
        jdbcTemplate.update("DELETE FROM url_tags WHERE url_id = ? AND tag_id = ?", urlId, tagId)
    }

    @Transactional
    override fun replaceUrlTags(urlId: Long, tagIds: Collection<Long>) {
        jdbcTemplate.update("DELETE FROM url_tags WHERE url_id = ?", urlId)
        if (tagIds.isEmpty()) return

        val distinctIds = tagIds.distinct()
        jdbcTemplate.batchUpdate(
            "INSERT INTO url_tags (url_id, tag_id, created_at) VALUES (?, ?, NOW()) ON CONFLICT DO NOTHING",
            distinctIds,
            distinctIds.size
        ) { ps, tagId ->
            ps.setLong(1, urlId)
            ps.setLong(2, tagId)
        }
    }
}
