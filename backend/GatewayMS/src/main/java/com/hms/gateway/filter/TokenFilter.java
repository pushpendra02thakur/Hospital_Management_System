package com.hms.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class TokenFilter extends AbstractGatewayFilterFactory<TokenFilter.Config> {
    private static final String SECRET = "bd372d359b1c173ba11ed36ca93e46eee264f20597b842c61ab0d9a390f7d466f553a289ff685ebdeae7380ba76ea7ac3a8ec0741430aeb0163f3aa1a6d25531";
    public TokenFilter(){
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config){
        return (exchange,chain)->{
            String path=exchange.getRequest().getPath().toString();
            if(path.equals("/user/login") || path.equals("/user/register")){
                return chain.filter(exchange.mutate().request(r->r.header("X-Secret-Key","SECRET")).build());
            }
            HttpHeaders headers=exchange.getRequest().getHeaders();
            if(!headers.containsKey(HttpHeaders.AUTHORIZATION)){
                throw new RuntimeException("Authorization Header is missing");
            }
            String authHeader=headers.getFirst(HttpHeaders.AUTHORIZATION);
            if(authHeader==null || !authHeader.startsWith("Bearer ")){
                throw new RuntimeException("Authorization Header is invalid");
            }
            String token=authHeader.substring(7);
            try{
                Claims claims=Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
                exchange=exchange.mutate().request(r->r.header("X-Secret-Key","SECRET")).build();

            }catch(Exception e){
                throw new RuntimeException("Token is invalid");
            }
            return chain.filter(exchange);
        };
    }

    public static class Config{

    }
}
