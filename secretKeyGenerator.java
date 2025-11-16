import java.security.SecureRandom;
import java.util.Base64;

public class secretKeyGenerator {
    public static void main(String[] args) {
        // 64바이트(512비트) 길이의 안전한 무작위 바이트 배열 생성
        // JWT 서명에는 256비트(32바이트) 이상이면 충분하지만, 64바이트를 권장합니다.
        SecureRandom random = new SecureRandom();
        byte[] keyBytes = new byte[64];
        random.nextBytes(keyBytes);

        // Base64로 인코딩하여 문자열로 변환 (application.properties에 넣기 위함)
        String secretKey = Base64.getEncoder().encodeToString(keyBytes);

        System.out.println("생성된 JWT 비밀 키:");
        System.out.println(secretKey);
    }
}