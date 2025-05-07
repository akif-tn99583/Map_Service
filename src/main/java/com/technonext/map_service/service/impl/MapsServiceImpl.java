package com.technonext.map_service.service.impl;

import com.technonext.map_service.repository.GeoCodingRepository;
import com.technonext.map_service.service.MapsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class MapsServiceImpl implements MapsService {
    private final GeoCodingRepository geoCodingRepository;
}
