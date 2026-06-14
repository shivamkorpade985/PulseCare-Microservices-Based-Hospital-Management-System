package com.hms.pharmacy.controller;

import com.hms.pharmacy.dto.ResponseDTO;
import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.service.SaleItemService;
import com.hms.pharmacy.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/pharmacy/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;
    private final SaleItemService saleItemService;

    @PostMapping("/create")
    public ResponseEntity<Long> createSale(@RequestBody SaleRequest request) throws HmsException {

        return new ResponseEntity<>(saleService.createSale(request), HttpStatus.CREATED);
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseDTO> updateSale(@RequestBody SaleDTO saleDTO) throws HmsException{
        saleService.updateSale(saleDTO);
        return new ResponseEntity<>(new ResponseDTO("Sale updated Successfully"),HttpStatus.OK);
    }

    @GetMapping("/getSaleItems/{saleId}")
    public ResponseEntity<List<SaleItemDTO>> getSaleItemsBySaleId(@PathVariable Long saleId) throws HmsException {
        return new ResponseEntity<>(saleItemService.getSaleItemsBySaleId(saleId), HttpStatus.OK);
    }

     @GetMapping("/get/{id}")
    public ResponseEntity<SaleDTO> getSaleById(@PathVariable Long id) throws HmsException {
        return new ResponseEntity<>(saleService.getSaleById(id), HttpStatus.OK);
     }

     @GetMapping("/getByPresciptionId/{id}")
    public ResponseEntity<SaleDTO> getSaleByPrescriptionId(@PathVariable Long id) throws HmsException {
        return new ResponseEntity<>(saleService.getSaleByPrescriptionId(id), HttpStatus.OK);
     }

}
