package fr.paris.lutece.plugins.oauth2.modules.franceconnect.business.service;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.http.HttpServletRequest;

import fr.paris.lutece.plugins.oauth2.modules.franceconnect.service.FranceConnectBeansProducer;
import fr.paris.lutece.plugins.oauth2.service.DataClientService;

/**
 * 
 * FranceConnectService
 *
 */
public class FranceConnectService {

	/**
	 * Return the DataClient url to call for initialize FranceConnect Authentication Process
	 * @param request the {@link HttpServletRequest}
	 * @param dataClientName the data client Name
	 * @return the DataClient url to call for initialize FranceConnect Authentication Process
	 */
	public static String getFranceConnectDataClientUrl(HttpServletRequest request,String dataClientName)
	{
		
		return CDI.current( ).select( DataClientService.class ).get( ).getDataClientUrl(request, dataClientName, FranceConnectBeansProducer.HANDLER_NAME);
		
	}
}
