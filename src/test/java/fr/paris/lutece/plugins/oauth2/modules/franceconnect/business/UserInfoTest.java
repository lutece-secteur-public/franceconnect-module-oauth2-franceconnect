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
package fr.paris.lutece.plugins.oauth2.modules.franceconnect.business;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.oauth2.service.MapperService;

/**
 * Reading of the FranceConnect user info, as UserInfoDataClient does it.
 */
public class UserInfoTest
{
    @Test
    public void testUserInfoIsRead( ) throws IOException
    {
        String strJson = "{\"sub\":\"abc\",\"given_name\":\"Angela Claire Louise\",\"family_name\":\"DUBOIS\",\"birthdate\":\"1962-08-24\","
                + "\"gender\":\"female\",\"birthplace\":\"75107\",\"birthcountry\":\"99100\",\"email\":\"angela@example.com\",\"unknown_claim\":\"x\","
                + "\"address\":{\"country\":\"France\",\"street_address\":\"26 rue Desaix\",\"postal_code\":\"75015\","
                + "\"formatted\":\"26 rue Desaix, 75015 Paris\",\"region\":\"Ile-de-France\",\"locality\":\"Paris\"}}";

        UserInfo userInfo = MapperService.parse( strJson, UserInfo.class );

        assertEquals( "abc", userInfo.getSub( ) );
        assertEquals( "Angela Claire Louise", userInfo.getGivenName( ) );
        assertEquals( "DUBOIS", userInfo.getFamilyName( ) );
        assertEquals( "1962-08-24", userInfo.getBirthDate( ) );
        assertEquals( "75107", userInfo.getBirthPlace( ) );
        assertEquals( "99100", userInfo.getBirthCountry( ) );
        assertEquals( "angela@example.com", userInfo.getEmail( ) );
        assertEquals( "France", userInfo.getAddressCountry( ) );
        assertEquals( "26 rue Desaix", userInfo.getAddressStreetAddress( ) );
        assertEquals( "75015", userInfo.getAddressPostalCode( ) );
        assertEquals( "26 rue Desaix, 75015 Paris", userInfo.getAddress( ) );
        assertEquals( "Ile-de-France", userInfo.getAddressRegion( ) );
    }
}
