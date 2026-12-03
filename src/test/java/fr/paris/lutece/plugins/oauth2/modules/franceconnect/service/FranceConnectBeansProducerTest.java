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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.oauth2.business.AuthClientConf;
import fr.paris.lutece.plugins.oauth2.business.AuthServerConf;
import fr.paris.lutece.plugins.oauth2.business.OIDCAuthServerConf;

/**
 * The FranceConnect server and client the producer builds from the oauth2-franceconnect.* properties, as the Spring
 * context of v7 declared them. The OIDC discovery case is left to the bench: OIDCAuthServerConf reads the Lutece
 * configuration when it is built, which needs a running webapp.
 */
public class FranceConnectBeansProducerTest
{
    private static final String ISSUER = "https://fcp.integ01.dev-franceconnect.fr";

    private final FranceConnectBeansProducer _producer = new FranceConnectBeansProducer( );

    @Test
    public void testServerWithExplicitEndpoints( )
    {
        AuthServerConf conf = _producer.produceAuthServerConf( false, Optional.of( ISSUER ), Optional.of( ISSUER + "/api/v1/authorize" ),
                Optional.of( ISSUER + "/api/v1/token" ), Optional.of( ISSUER + "/api/v1/logout" ), true, Optional.of( "RS256, ES256" ), Optional.empty( ) );

        assertFalse( conf instanceof OIDCAuthServerConf );
        assertEquals( FranceConnectBeansProducer.BEAN_SERVER, conf.getName( ) );
        assertEquals( ISSUER, conf.getIssuer( ) );
        assertEquals( ISSUER + "/api/v1/authorize", conf.getAuthorizationEndpointUri( ) );
        assertEquals( ISSUER + "/api/v1/token", conf.getTokenEndpointUri( ) );
        assertEquals( ISSUER + "/api/v1/logout", conf.getLogoutEndpointUri( ) );
        assertTrue( conf.isEnableJwtParser( ) );
        assertEquals( Set.of( "RS256", "ES256" ), conf.getIDTokenSignatureAlgorithmNames( ) );
        assertEquals( "", conf.getJwksEndpointUri( ) );
    }

    @Test
    public void testServerWithoutAlgorithmsHasAnEmptySet( )
    {
        AuthServerConf conf = _producer.produceAuthServerConf( false, Optional.of( ISSUER ), Optional.empty( ), Optional.empty( ), Optional.empty( ), false,
                Optional.empty( ), Optional.empty( ) );

        assertTrue( conf.getIDTokenSignatureAlgorithmNames( ).isEmpty( ) );
        assertEquals( "", conf.getAuthorizationEndpointUri( ) );
    }

    @Test
    public void testClient( )
    {
        AuthClientConf conf = _producer.produceAuthClientConf( Optional.of( "id" ), Optional.of( "secret" ), false, true, Optional.empty( ),
                Optional.of( "https://moncompte.paris.fr" ) );

        assertEquals( "id", conf.getClientId( ) );
        assertEquals( "secret", conf.getClientSecret( ) );
        assertFalse( conf.isPublic( ) );
        assertTrue( conf.isPkce( ) );
        assertEquals( "", conf.getRedirectUri( ) );
        assertEquals( "https://moncompte.paris.fr", conf.getPostLogoutRedirectUri( ) );
    }

    @Test
    public void testCommaSeparatedValues( )
    {
        assertEquals( List.of( "openid", "profile", "email" ), List.copyOf( FranceConnectBeansProducer.toSet( Optional.of( "openid, profile,,email " ) ) ) );
        assertTrue( FranceConnectBeansProducer.toSet( Optional.empty( ) ).isEmpty( ) );
    }
}
