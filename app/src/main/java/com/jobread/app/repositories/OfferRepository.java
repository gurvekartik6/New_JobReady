package com.jobread.app.repositories;

import com.jobread.app.database.dao.OfferDao;
import com.jobread.app.database.entities.OfferEntity;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import io.reactivex.rxjava3.core.*;

@Singleton
public class OfferRepository {
    private final OfferDao mDao;

    @Inject
    public OfferRepository(OfferDao dao) { this.mDao = dao; }

    public Completable insert(OfferEntity offer) { return mDao.insert(offer); }
    public Completable update(OfferEntity offer) { return mDao.update(offer); }
    public Completable delete(OfferEntity offer) { return mDao.delete(offer); }
    public Flowable<List<OfferEntity>> getAllOffers(String userId) { return mDao.getAllOffers(userId); }
    public Single<OfferEntity> getOfferById(String id) { return mDao.getOfferById(id); }
    public Single<Integer> getOfferCount(String userId) { return mDao.getOfferCount(userId); }
}
