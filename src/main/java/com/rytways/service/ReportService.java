package com.rytways.service;

import java.io.FileNotFoundException;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.CheckOutTransaction;
import com.rytways.model.PalletTransaction;
import com.rytways.model.ReelTransaction;
import com.rytways.model.ReleaseTrack;
import com.rytways.model.ReleaseTrackItems;

import net.sf.jasperreports.engine.JRException;

public interface ReportService {

	//
	StreamingResponseBody exportReport(int poId) throws FileNotFoundException, JRException;

	// Pallet

	String exportReportTransaction(PalletTransaction palletTransaction) throws FileNotFoundException, JRException;

	String exportPalCheckOutTransaction(CheckOutTransaction palletTransaction)
			throws FileNotFoundException, JRException;

	// Real

	String exportReportRealTransaction(ReelTransaction reelTransaction) throws FileNotFoundException, JRException;

	String exportMaterialReport(int storesRequestId) throws FileNotFoundException, JRException;

	StreamingResponseBody exportReleaseReport() throws FileNotFoundException, JRException;

	StreamingResponseBody exportReleaseReport(ReleaseTrackItems release) throws FileNotFoundException, JRException;

	StreamingResponseBody exportReleaseReportForAllActivitiesScopeOfWork(ReleaseTrack release)
			throws FileNotFoundException, JRException;

	StreamingResponseBody exportReleaseReportForAllActivities(ReleaseTrack release)
			throws FileNotFoundException, JRException;

}