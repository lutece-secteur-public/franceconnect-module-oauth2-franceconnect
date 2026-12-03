/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.oauth2.modules.franceconnect.service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import fr.paris.lutece.plugins.oauth2.business.AuthClientConf;
import fr.paris.lutece.plugins.oauth2.business.AuthServerConf;
import fr.paris.lutece.plugins.oauth2.business.OIDCAuthServerConf;
import fr.paris.lutece.plugins.oauth2.jwt.JWTParser;
import fr.paris.lutece.plugins.oauth2.modules.franceconnect.dataclient.UserInfoDataClient;
import fr.paris.lutece.plugins.oauth2.service.DataClientService;
import fr.paris.lutece.plugins.oauth2.service.TokenService;
import fr.paris.lutece.plugins.oauth2.web.CallbackHandler;
import fr.paris.lutece.portal.service.util.CdiHelper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Produces the FranceConnect beans that the Spring context oauth2-franceconnect_context.xml declared in v7, with the
 * same names, configured by the oauth2-franceconnect.* properties: the authorization server, the client, the callback
 * handler franceConnectHandler and the data client userinfo.
 */
@ApplicationScoped
public class FranceConnectBeansProducer
{
    public static final String BEAN_SERVER = "oauth2-franceconnect.server";
    public static final String BEAN_CLIENT = "oauth2-franceconnect.client";
    public static final String BEAN_CALLBACK_HANDLER = "oauth2-franceconnect.callbackHandler";
    public static final String BEAN_USER_INFO_CLIENT = "oauth2-franceconnect.userInfoClient";
    public static final String HANDLER_NAME = "franceConnectHandler";
    public static final String DATA_CLIENT_NAME = "userinfo";
    private static final String DEFAULT_JWT_PARSER = "oauth2.jjwtJWTParser";
    private static final String SEPARATOR = ",";

    @Inject
    private DataClientService _dataClientService;

    @Inject
    private TokenService _tokenService;

    /**
     * Produces the FranceConnect authorization server. With oidcDiscovery, only the issuer is read and the endpoints come
     * from its OpenID configuration; otherwise the endpoints are the configured ones.
     *
     * @param bOidcDiscovery
     *            true to read the server configuration from the issuer
     * @param issuer
     *            the issuer
     * @param authorizationEndpointUri
     *            the authorization endpoint
     * @param tokenEndpointUri
     *            the token endpoint
     * @param logoutEndpointUri
     *            the logout endpoint
     * @param bEnableJwtParser
     *            true to parse the ID token as a JWT
     * @param idTokenSignatureAlgorithmNames
     *            the accepted signature algorithms of the ID token, comma separated
     * @param jwksEndpointUri
     *            the JWKS endpoint
     * @return the authorization server
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_SERVER )
    public AuthServerConf produceAuthServerConf( @ConfigProperty( name = "oauth2-franceconnect.server.oidcDiscovery", defaultValue = "false" ) boolean bOidcDiscovery,
            @ConfigProperty( name = "oauth2-franceconnect.server.issuer" ) Optional<String> issuer,
            @ConfigProperty( name = "oauth2-franceconnect.server.authorizationEndpointUri" ) Optional<String> authorizationEndpointUri,
            @ConfigProperty( name = "oauth2-franceconnect.server.tokenEndpointUri" ) Optional<String> tokenEndpointUri,
            @ConfigProperty( name = "oauth2-franceconnect.server.logoutEndpointUri" ) Optional<String> logoutEndpointUri,
            @ConfigProperty( name = "oauth2-franceconnect.server.enableJwtParser", defaultValue = "false" ) boolean bEnableJwtParser,
            @ConfigProperty( name = "oauth2-franceconnect.server.iDTokenSignatureAlgorithmNames" ) Optional<String> idTokenSignatureAlgorithmNames,
            @ConfigProperty( name = "oauth2-franceconnect.server.jwksEndpointUri" ) Optional<String> jwksEndpointUri )
    {
        if ( bOidcDiscovery )
        {
            OIDCAuthServerConf conf = new OIDCAuthServerConf( );
            conf.setName( BEAN_SERVER );
            issuer.ifPresent( conf::setIssuer );
            return conf;
        }

        return new AuthServerConf( BEAN_SERVER, issuer.orElse( "" ), authorizationEndpointUri.orElse( "" ), tokenEndpointUri.orElse( "" ),
                logoutEndpointUri.orElse( "" ), bEnableJwtParser, toSet( idTokenSignatureAlgorithmNames ), jwksEndpointUri.orElse( "" ) );
    }

    /**
     * Produces the FranceConnect client.
     *
     * @param clientId
     *            the client id
     * @param clientSecret
     *            the client secret
     * @param bPublic
     *            true for a public client, which sends no secret
     * @param bPkce
     *            true to use PKCE
     * @param redirectUri
     *            the redirect URI, the OAuth2 callback servlet when empty
     * @param postLogoutRedirectUri
     *            the URI to go back to after the logout
     * @return the client
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_CLIENT )
    public AuthClientConf produceAuthClientConf( @ConfigProperty( name = "oauth2-franceconnect.client.clientId" ) Optional<String> clientId,
            @ConfigProperty( name = "oauth2-franceconnect.client.clientSecret" ) Optional<String> clientSecret,
            @ConfigProperty( name = "oauth2-franceconnect.client.public", defaultValue = "false" ) boolean bPublic,
            @ConfigProperty( name = "oauth2-franceconnect.client.pkce", defaultValue = "false" ) boolean bPkce,
            @ConfigProperty( name = "oauth2-franceconnect.client.redirectUri" ) Optional<String> redirectUri,
            @ConfigProperty( name = "oauth2-franceconnect.client.postLogoutRedirectUri" ) Optional<String> postLogoutRedirectUri )
    {
        return new AuthClientConf( clientId.orElse( "" ), clientSecret.orElse( "" ), redirectUri.orElse( "" ), bPublic, bPkce,
                postLogoutRedirectUri.orElse( "" ) );
    }

    /**
     * Produces the callback handler franceConnectHandler, on the FranceConnect server and client by default.
     *
     * @param server
     *            the name of the authorization server bean
     * @param client
     *            the name of the client bean
     * @param jwtParser
     *            the name of the JWT parser bean
     * @param bDefault
     *            true if this handler is the default one
     * @return the callback handler
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_CALLBACK_HANDLER )
    public CallbackHandler produceCallbackHandler( @ConfigProperty( name = "oauth2-franceconnect.callbackHandler.server" ) Optional<String> server,
            @ConfigProperty( name = "oauth2-franceconnect.callbackHandler.client" ) Optional<String> client,
            @ConfigProperty( name = "oauth2-franceconnect.callbackHandler.jwtParser" ) Optional<String> jwtParser,
            @ConfigProperty( name = "oauth2-franceconnect.callbackHandler.default", defaultValue = "false" ) boolean bDefault )
    {
        return new CallbackHandler( HANDLER_NAME, CdiHelper.getReference( AuthServerConf.class, server.orElse( BEAN_SERVER ) ),
                CdiHelper.getReference( AuthClientConf.class, client.orElse( BEAN_CLIENT ) ),
                CdiHelper.getReference( JWTParser.class, jwtParser.orElse( DEFAULT_JWT_PARSER ) ), bDefault, _dataClientService, _tokenService );
    }

    /**
     * Produces the data client userinfo, which reads the FranceConnect user info with the FranceConnect server and client
     * by default.
     *
     * @param server
     *            the name of the authorization server bean
     * @param client
     *            the name of the client bean
     * @param dataServerUri
     *            the user info endpoint
     * @param tokenMethod
     *            how the token is sent
     * @param scopes
     *            the scopes, comma separated
     * @param acrValues
     *            the ACR values (eIDAS level), comma separated
     * @param jwtParser
     *            the name of the JWT parser bean
     * @param bDefault
     *            true if this data client is the default one
     * @return the data client
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_USER_INFO_CLIENT )
    public UserInfoDataClient produceUserInfoDataClient( @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.server" ) Optional<String> server,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.client" ) Optional<String> client,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.dataServerUri" ) Optional<String> dataServerUri,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.tokenMethod" ) Optional<String> tokenMethod,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.scopes" ) Optional<String> scopes,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.acrValues" ) Optional<String> acrValues,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.jwtParser" ) Optional<String> jwtParser,
            @ConfigProperty( name = "oauth2-franceconnect.dataclient.userinfo.default", defaultValue = "false" ) boolean bDefault )
    {
        UserInfoDataClient dataClient = new UserInfoDataClient( );
        dataClient.setName( DATA_CLIENT_NAME );
        dataServerUri.ifPresent( dataClient::setDataServerUri );
        tokenMethod.ifPresent( dataClient::setTokenMethod );
        Set<String> setScopes = toSet( scopes );
        if ( !setScopes.isEmpty( ) )
        {
            dataClient.setScope( setScopes );
        }
        Set<String> setAcrValues = toSet( acrValues );
        if ( !setAcrValues.isEmpty( ) )
        {
            dataClient.setAcrValuesSet( setAcrValues );
        }
        dataClient.setDefault( bDefault );
        dataClient.setAuthServerConf( CdiHelper.getReference( AuthServerConf.class, server.orElse( BEAN_SERVER ) ) );
        dataClient.setAuthClientConf( CdiHelper.getReference( AuthClientConf.class, client.orElse( BEAN_CLIENT ) ) );
        dataClient.setJWTParser( CdiHelper.getReference( JWTParser.class, jwtParser.orElse( DEFAULT_JWT_PARSER ) ) );

        return dataClient;
    }

    /**
     * Splits a comma separated value into a set of trimmed, non empty values.
     *
     * @param value
     *            the value
     * @return the values, empty when the value is absent
     */
    static Set<String> toSet( Optional<String> value )
    {
        Set<String> setValues = new LinkedHashSet<>( );
        value.ifPresent( strValue -> Arrays.stream( strValue.split( SEPARATOR ) ).map( String::trim ).filter( s -> !s.isEmpty( ) )
                .forEach( setValues::add ) );
        return setValues;
    }
}
