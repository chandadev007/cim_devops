package com.main.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.main.repository.T24;

@Service
public class T24Service {

    private final T24 t24;

    public T24Service(T24 t24) {
        this.t24 = t24;
    }

    public List<Map<String, String>> getCifInfo(String cif) {
        return t24.getCifInfo(cif);
    }

    public List<Map<String, Object>> getCollateralListFromT24() {
        return t24.getCollateralListFromT24();
    }
}
