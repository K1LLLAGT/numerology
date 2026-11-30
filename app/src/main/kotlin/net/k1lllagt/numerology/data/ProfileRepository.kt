package net.k1lllagt.numerology.data

import kotlinx.coroutines.flow.Flow
import net.k1lllagt.numerology.data.db.Profile
import net.k1lllagt.numerology.data.db.ProfileDao

class ProfileRepository(private val dao: ProfileDao) {

    val profiles: Flow<List<Profile>> = dao.observeAll()

    suspend fun getById(id: Long): Profile? = dao.getById(id)

    suspend fun getMe(): Profile? = dao.getMe()

    suspend fun save(profile: Profile): Long = dao.insert(profile)

    suspend fun update(profile: Profile) = dao.update(profile)

    suspend fun delete(profile: Profile) = dao.delete(profile)

    suspend fun deleteAll() = dao.deleteAll()
}
