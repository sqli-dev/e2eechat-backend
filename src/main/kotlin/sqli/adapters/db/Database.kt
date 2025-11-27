package sqli.adapters.db

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import kotlin.reflect.KClass

@Component
open class Database {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Transactional
    open fun <T : Any> save(entity: T): T {
        return entityManager.merge(entity)
    }

    @Transactional(readOnly = true)
    open fun <T : Any> select(
        clazz: KClass<T>,
        jpqlWhere: String = "",
        params: Map<String, Any> = emptyMap()
    ): List<T> {
        val queryString = if (jpqlWhere.isBlank())
            "SELECT e FROM ${clazz.simpleName} e"
        else
            "SELECT e FROM ${clazz.simpleName} e WHERE $jpqlWhere"
        val query = entityManager.createQuery(queryString, clazz.java)
        params.forEach { (k, v) -> query.setParameter(k, v) }
        return query.resultList
    }

    @Transactional
    open fun <T : Any> update(
        clazz: KClass<T>,
        jpqlSet: String,
        where: String,
        params: Map<String, Any> = emptyMap()
    ): Int {
        val queryString = "UPDATE ${clazz.simpleName} e SET $jpqlSet WHERE $where"
        val query = entityManager.createQuery(queryString)
        params.forEach { (k, v) -> query.setParameter(k, v) }
        return query.executeUpdate()
    }

    @Transactional(readOnly = true)
    open fun <T : Any> findById(clazz: KClass<T>, id: Int): T? {
        return entityManager.find(clazz.java, id)
    }

    @Transactional
    open fun <T : Any> deleteById(clazz: KClass<T>, id: Int): Boolean {
        val entity = entityManager.find(clazz.java, id)
        return if (entity != null) {
            entityManager.remove(entity)
            true
        } else false
    }
}