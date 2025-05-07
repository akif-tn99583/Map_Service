package com.technonext.map_service.controller;

import com.technonext.map_service.constant.AppRoutes;
import com.technonext.map_service.service.MapsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(AppRoutes.MapsController.ROOT_URL)
public class MapsController {
    private final MapsService mapsService;
}
