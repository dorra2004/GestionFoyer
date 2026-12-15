package tn.esprit.gestionfoyer.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ReservationExecutionTimeAspect {

    @Around("execution(* tn.esprit.gestionfoyer.service.ReservationServiceImpl.ajouterReservation(..))")
    public Object mesurerTempsExecutionAjoutReservation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
            log.info("Temps d'exécution de {} : {} ms",
                    joinPoint.getSignature().toShortString(),
                    elapsedMillis);
        }
    }
}
