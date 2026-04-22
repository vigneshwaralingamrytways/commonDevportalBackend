package com.rytways.service;

import java.io.FileNotFoundException;

import net.sf.jasperreports.engine.JRException;

public interface AccountsReportService {

	String exportAccountsReport(int paymentId) throws FileNotFoundException, JRException;
	
	String exportPoAdvance(int paymentId) throws FileNotFoundException, JRException;

	
}
