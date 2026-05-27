package com.jobread.app.viewmodels;

import androidx.lifecycle.*;
import com.jobread.app.database.entities.OfferEntity;
import com.jobread.app.repositories.OfferRepository;
import com.jobread.app.utils.PreferenceManager;
import java.util.*;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class OfferCompareViewModel extends ViewModel {

    private final OfferRepository mRepo;
    private final PreferenceManager mPrefs;
    private final CompositeDisposable mDisposables = new CompositeDisposable();

    private final MutableLiveData<List<OfferEntity>> mOffersLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> mErrorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mSaveSuccessLiveData = new MutableLiveData<>();

    // City cost-of-living index (100 = national average)
    private static final Map<String, Integer> COL_INDEX;
    static {
        COL_INDEX = new HashMap<>();
        COL_INDEX.put("San Francisco, CA", 185);
        COL_INDEX.put("New York, NY", 175);
        COL_INDEX.put("Seattle, WA", 155);
        COL_INDEX.put("Austin, TX", 120);
        COL_INDEX.put("Denver, CO", 130);
        COL_INDEX.put("Chicago, IL", 115);
        COL_INDEX.put("Boston, MA", 160);
        COL_INDEX.put("Los Angeles, CA", 165);
        COL_INDEX.put("Menlo Park, CA", 190);
        COL_INDEX.put("Mountain View, CA", 188);
        COL_INDEX.put("Cupertino, CA", 186);
        COL_INDEX.put("Los Gatos, CA", 184);
        COL_INDEX.put("Redmond, WA", 148);
        COL_INDEX.put("Remote", 100);
    }

    public OfferCompareViewModel(OfferRepository repo, PreferenceManager prefs) {
        mRepo = repo; mPrefs = prefs;
    }

    public LiveData<List<OfferEntity>> getOffers() { return mOffersLiveData; }
    public LiveData<Boolean> getLoading() { return mLoadingLiveData; }
    public LiveData<String> getError() { return mErrorLiveData; }
    public LiveData<Boolean> getSaveSuccess() { return mSaveSuccessLiveData; }

    public void loadOffers() {
        String userId = mPrefs.getUserId();
        if (userId == null) return;
        mLoadingLiveData.setValue(true);
        mDisposables.add(
            mRepo.getAllOffers(userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(offers -> {
                    mOffersLiveData.setValue(offers);
                    mLoadingLiveData.setValue(false);
                }, e -> {
                    mErrorLiveData.setValue(e.getMessage());
                    mLoadingLiveData.setValue(false);
                })
        );
    }

    public void saveOffer(OfferEntity offer) {
        mDisposables.add(
            mRepo.insert(offer)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> mSaveSuccessLiveData.setValue(true),
                        e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public void deleteOffer(OfferEntity offer) {
        mDisposables.add(
            mRepo.delete(offer)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {}, e -> mErrorLiveData.setValue(e.getMessage()))
        );
    }

    public double getCostAdjustedSalary(OfferEntity offer) {
        String city = offer.getCity() != null ? offer.getCity() : "";
        int index = COL_INDEX.containsKey(city) ? COL_INDEX.get(city) : 130;
        return (offer.getTotalAnnualComp() / index) * 100.0;
    }

    public String getCityColIndex(String city) {
        int index = COL_INDEX.containsKey(city) ? COL_INDEX.get(city) : 130;
        return index + "/100";
    }

    @Override protected void onCleared() { super.onCleared(); mDisposables.clear(); }
}
