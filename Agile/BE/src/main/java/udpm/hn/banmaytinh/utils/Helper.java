package udpm.hn.banmaytinh.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.infrastructure.constant.PaginationConstant;

import java.text.Normalizer;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Helper {

    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#&!";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Map<Character, Character> SPECIAL_CHAR_MAP = new HashMap<>();

    static {
        SPECIAL_CHAR_MAP.put('đ', 'd');
        SPECIAL_CHAR_MAP.put('Đ', 'D');
        SPECIAL_CHAR_MAP.put('ơ', 'o');
        SPECIAL_CHAR_MAP.put('Ơ', 'O');
        SPECIAL_CHAR_MAP.put('ớ', 'o');
        SPECIAL_CHAR_MAP.put('ờ', 'o');
        SPECIAL_CHAR_MAP.put('ở', 'o');
        SPECIAL_CHAR_MAP.put('ỡ', 'o');
        SPECIAL_CHAR_MAP.put('ợ', 'o');
        SPECIAL_CHAR_MAP.put('ố', 'o');
        SPECIAL_CHAR_MAP.put('ồ', 'o');
        SPECIAL_CHAR_MAP.put('ổ', 'o');
        SPECIAL_CHAR_MAP.put('ỗ', 'o');
        SPECIAL_CHAR_MAP.put('ộ', 'o');
        SPECIAL_CHAR_MAP.put('ă', 'a');
        SPECIAL_CHAR_MAP.put('ắ', 'a');
        SPECIAL_CHAR_MAP.put('ằ', 'a');
        SPECIAL_CHAR_MAP.put('ẵ', 'a');
        SPECIAL_CHAR_MAP.put('ặ', 'a');
        SPECIAL_CHAR_MAP.put('â', 'a');
        SPECIAL_CHAR_MAP.put('ấ', 'a');
        SPECIAL_CHAR_MAP.put('ầ', 'a');
        SPECIAL_CHAR_MAP.put('ẩ', 'a');
        SPECIAL_CHAR_MAP.put('ẫ', 'a');
        SPECIAL_CHAR_MAP.put('ậ', 'a');
        SPECIAL_CHAR_MAP.put('ư', 'u');
        SPECIAL_CHAR_MAP.put('ứ', 'u');
        SPECIAL_CHAR_MAP.put('ừ', 'u');
        SPECIAL_CHAR_MAP.put('ử', 'u');
        SPECIAL_CHAR_MAP.put('ữ', 'u');
        SPECIAL_CHAR_MAP.put('ự', 'u');
    }

    public static Pageable createPageable(PageableRequest request, String defaultSortBy) {
        Integer pageNumber = request.getPage();
        int page = (pageNumber <= 0) ? 1 : pageNumber;

        Integer sizeNumber = request.getSize();
        int size = (sizeNumber <= 0) ? PaginationConstant.DEFAULT_SIZE : sizeNumber;

        Sort.Direction direction = Sort.Direction.DESC;
        if (request.getOrderBy() != null) {
            try {
                direction = Sort.Direction.fromString(request.getOrderBy());
            } catch (IllegalArgumentException ignored) {
                direction = Sort.Direction.DESC;
            }
        }

        String sortBy = (request.getSortBy() == null || request.getSortBy().isEmpty())
                ? defaultSortBy
                : request.getSortBy();

        return PageRequest.of(page - 1, size, Sort.by(direction, sortBy));
    }

    public static Pageable createPageable(PageableRequest request) {
        return createPageable(request, "created_date");
    }

    public static Pageable createPageableWithoutSort(PageableRequest request) {
        Integer pageNumber = request.getPage();
        int page = (pageNumber == null || pageNumber <= 0) ? 1 : pageNumber;

        Integer sizeNumber = request.getSize();
        int size = (sizeNumber == null || sizeNumber <= 0) ? PaginationConstant.DEFAULT_SIZE : sizeNumber;

        return PageRequest.of(page - 1, size);
    }

    public static ResponseEntity<?> createResponseEntity(ResponseObject<?> responseObject) {
        return new ResponseEntity<>(responseObject, responseObject.getStatus());
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        String regex = "^0[0-9]{9,10}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(phoneNumber);
        return !matcher.matches();
    }

    public static String replaceManySpaceToOneSpace(String value) {
        return value.replaceAll("\\s+", " ").trim();
    }

    public static String generateCodeFromName(String value) {
        String upperCaseString = value.toUpperCase();

        StringBuilder builder = new StringBuilder();
        for (char character : upperCaseString.toCharArray()) {
            if (SPECIAL_CHAR_MAP.containsKey(character)) {
                builder.append(SPECIAL_CHAR_MAP.get(character));
            } else {
                builder.append(character);
            }
        }

        String normalizedString = Normalizer.normalize(builder.toString(), Normalizer.Form.NFD);
        String withoutAccentString = normalizedString.replaceAll("\\p{M}", "").trim();
        return withoutAccentString.replaceAll("\\s+", "_");
    }

    public static String generateSequentialCode(List<String> existingCodes, String prefix, int digits) {
        int maxNumber = 0;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix) + "(\\d{" + digits + "})$");

        for (String code : existingCodes) {
            if (code == null) {
                continue;
            }
            Matcher matcher = pattern.matcher(code);
            if (matcher.matches()) {
                int currentNumber = Integer.parseInt(matcher.group(1));
                maxNumber = Math.max(maxNumber, currentNumber);
            }
        }

        return prefix + String.format("%0" + digits + "d", maxNumber + 1);
    }

    public static String generateRandomPassword(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(PASSWORD_CHARS.charAt(SECURE_RANDOM.nextInt(PASSWORD_CHARS.length())));
        }
        return builder.toString();
    }
}
