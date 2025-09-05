import org.w3c.dom.ls.LSOutput;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Test {

    public int maxPiles(int[] piles) {
        int maxCoins = 0;

        Arrays.sort(piles);

        var tailPivot = piles.length - 1;


        for (int i = 0; i < piles.length; i += 3) {
            maxCoins += piles[tailPivot - 1];
            tailPivot -= 2;
        }

        return maxCoins;
    }

    public int takeCharacters(String s, int k) {
        if (s.length() < 3)
            return -1;

        int min = 0;

        Map<Character, Integer> frequencies = new HashMap<>();

        for (char ch : s.toCharArray())
            frequencies.put(ch, frequencies.getOrDefault(ch, 0) + 1);

        if (frequencies.values().size() < 3)
            return -1;

        if (frequencies.values().stream().anyMatch(integer -> integer < k))
            return -1;

        return min;
    }

    public int arraySign(int[] nums) {
        int result = 1;

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == 0)
                return 0;
            result *= Integer.compare(nums[i], 0);
        }

        return Integer.compare(result, 0);
    }

    public int maximumCount(int[] nums) {
        int negCount = 0;
        int posCount = 0;

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] < 0)
                negCount++;
            else if (nums[i] > 0)
                posCount++;
        }
        return Integer.max(negCount, posCount);
    }

    public int shortestSubarray(int[] nums, int k) {
        int sum = 0;
        int shortest = -1; // 4
        int lastShortest = 10 ^ 5; // 4

        if (nums.length == 1) {
            return nums[0] >= k ? 1 : -1;
        }

        for (int a = 0; a < nums.length; a++) {

            for (int i = 0; i < a; i++) {
                sum += nums[i];
            }

            if (sum >= k && lastShortest >= a) {
                shortest = a;
                lastShortest = shortest;
            }

            if (lastShortest == 1)
                return shortest;

            sum = 0;

            for (int i = a; i < nums.length; i++) {
                sum += nums[i];
            }

            if (sum >= k && lastShortest >= nums.length - a) {
                shortest = nums.length - a;
                lastShortest = shortest;
            }

            if (lastShortest == 1)
                return shortest;

            sum = 0;

        }
        return shortest;
    }

    public int numUniqueEmails(String... emails) {
        return (int) Arrays.stream(emails)
                .map(e -> e.contains(".") ? e.split("\\.")[0] : e)
                .map(s -> s.contains("+") ? s.split("\\+")[0] : s)
                .distinct()
                .count();

    }

    public String mostCommonWord(String paragraph, String[] banned) {

        String mostCommon = "";

        List<String> bannedList = new ArrayList<>(Arrays.asList(banned));

        Map<String, Integer> occ = new HashMap<>();

        String filtered = paragraph
                .toLowerCase()
                .replaceAll("\\W+", " ");

        String[] words = filtered.split("\\s+");

        for (int i = 0; i < words.length; i++) {
            String trimmed = words[i].trim();
            occ.put(trimmed, occ.getOrDefault(trimmed, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : occ.entrySet()) {
            if (bannedList.contains(entry.getKey()))
                occ.put(entry.getKey(), 0);
            else
                mostCommon = entry.getValue() > occ.getOrDefault(mostCommon, 0) ? entry.getKey() : "def";
        }

        return mostCommon;

    }

    public boolean areNumbersAscending(String s) {

        var list = Arrays.stream(s.split(" ")).filter(this::isNumber).map(Integer::valueOf).collect(Collectors.toList());
        int last = list.get(0);

        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) <= last)
                return false;
            last = list.get(i);
        }

        return true;

    }

    public String longestCommonPrefix(String[] strs) {
        String prefix = "";
        strs = Arrays.stream(strs).sorted(Comparator.comparingInt(String::length)).toArray(String[]::new);
        String min = strs[0];
        System.out.println(Arrays.toString(strs));

        System.out.println("took " + min + " as pivot");
        boolean pass = true;

        int right;

        for (int left = 0; left < min.length(); left++) {
            right = min.length();

            for (int i = 1; i < strs.length; i++) {
                System.out.println("Searching for substring: " + min.substring(left, right) +
                        " r: " + right + " , l: " + left + " target: " + strs[i]);
                if (strs[i].contains(min.substring(left, right))) {
                    pass = true;
                    prefix = min.substring(left, right);
                    System.out.println("prefix " + prefix + " passed for " + strs[i]);
                } else {
                    pass = false;
                    System.out.println("pass failed for prefix " + prefix);
                    i = 1;
                    right--;

                }
            }
            if (pass) {
                return prefix;
            } else {
                System.out.println("found prefix: " + prefix + " but it has no all match");
            }
        }

        return prefix;
    }

    public boolean isValidSudoku(char[][] board) {

        List<Character> row = new ArrayList<>();
        List<Character> col = new ArrayList<>();
        List<Character> square = new ArrayList<>();

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {

                if (row.contains(board[i][j]))
                    return false;

                if (col.contains(board[j][i]))
                    return false;

                if (board[i][j] != '.') {
                    row.add(board[i][j]);
                }

                if (board[j][i] != '.') {
                    col.add(board[j][i]);
                }
            }
            row = new ArrayList<>();
            col = new ArrayList<>();
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = i * 3; k < (i + 1) * 3; k++) {
                    for (int l = j * 3; l < (j + 1) * 3; l++) {
                        if (square.contains(board[j][i]))
                            return false;

                        if (board[i][j] != '.') {
                            square.add(board[i][j]);
                        }
                    }
                }
                square = new ArrayList<>();
            }
        }

        return true;
    }


    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        LinkedList<Integer> total = new LinkedList<>();

        for (int i = 0; i < nums1.length; i++) {
            total.add(nums1[i]);
        }

        for (int i = nums1.length; i < nums1.length + nums2.length; i++) {
            total.add(nums2[i - nums1.length]);
        }

        total.sort(Integer::compareTo);
        int size = total.size();

        return size % 2 == 1
                ? total.get(size / 2)
                : (total.get(size / 2) + total.get((size / 2) - 1)) / 2.0;
    }

    public boolean isNumber(String str) {
        return str.chars().map(ch -> (char) ch).allMatch(Character::isDigit);
    }

    public int strStr(String haystack, String needle) {
        if (!haystack.contains(needle))
            return -1;

        for (int i = 0; i < haystack.length(); i++) {
            if (haystack.charAt(i) == needle.charAt(0)) {
                if (haystack.substring(i, i + needle.length()).equals(needle))
                    return i;

            }
        }
        return -1;
    }

    public int[] twoSumV1(int[] nums, int target) {

        for (int i = 0; i < nums.length; i++) {
            for (int j = 0; j < nums.length; j++) {
                if (i == j)
                    continue;
                if (nums[i] + nums[j] == target) {
                    return new int[]{i, j};
                }
            }
        }

        return new int[2];

    }

    public int missingNumber(int[] nums) {

        int total = Arrays.stream(nums).sum();
        int real = ((nums.length - 1) * nums.length) / 2;

        return real - total;
    }

    public boolean isSubsequence(String s, String t) { // s = "abc", t = "ahbgdc" -> "hdgbc" -> "hdgc" -> "hdg"


        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            char source = s.charAt(i);

            sb.append(t.chars().mapToObj(ch -> (char) ch)
                    .filter(target -> target == source).reduce((a, res) -> (char) (res + a)).orElse(' '));
        }


        return s.contains(sb.toString());
    }

    public int[][] setZeroes(int[][] matrix) {
        List<int[]> coordinates = new LinkedList<>();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] == 0) {
                    coordinates.add(new int[]{i, j});
                }
            }
        }

        coordinates.forEach(c -> {
            System.out.println(Arrays.toString(c));
        });
        for (int i = 0; i < coordinates.size(); i++) {
            for (int j = 0; j < matrix[coordinates.get(i)[0]].length; j++) {
                matrix[coordinates.get(i)[0]][j] = 0;
            }

            System.out.println(Arrays.deepToString(matrix));

            for (int j = 0; j < matrix.length; j++) {
                matrix[j][coordinates.get(i)[1]] = 0;
            }
        }
        return matrix;
    }

    public String gcdOfStrings(String str1, String str2) {

        String source = str1.length() < str2.length() ? str1 : str2;
        String target = str1.length() < str2.length() ? str2 : str1;

        String gdc = source;

        while (gdc.length() > 0) {

            if (target.length() % gdc.length() != 0 || source.length() % gdc.length() != 0) {
                gdc = gdc.substring(0, gdc.length() - 1);
                continue;
            }

            if (gdc.repeat(target.length() / gdc.length()).equals(target) &&
                    gdc.repeat(source.length() / gdc.length()).equals(source)) {
                return gdc;
            }

            gdc = gdc.substring(0, gdc.length() - 1);

        }

        return gdc;
    }

    public boolean isPalindrome(int x) {
        if (x == 0)
            return true;
        if (x < 0)
            return false;
        if (x % 10 == 0)
            return false;

        String str = String.valueOf(x);
        return new StringBuilder(str).reverse().toString().equals(str);
    }

    public int findNonMinOrMax(int[] nums) {

        if (nums.length <= 2)
            return -1;

        Arrays.sort(nums);

        return nums[2];
    }

    static class KthLargest {
        int k;
        int[] nums;

        public KthLargest(int k, int[] nums) {
            this.k = k;
            this.nums = nums;
        }


        public int add(int val) {
            if (nums.length == 0) {
                return val;
            }

            Arrays.sort(nums);
            int current = nums[nums.length - k];

            if (val <= current) {
                return current;
            }
            nums[0] = val;
            Arrays.sort(nums);

            return nums[nums.length - k];

        }
    }

    public int removeDuplicates(int[] nums) {

        int range = nums.length;
        if (nums.length < 3) {
            return nums.length;
        }
        if (nums.length == 3 && isTriplet(nums)) {
            nums[2] = 0;
            return 2;
        }
        for (int i = 0; i < range; i++) {
            System.out.println("i: " + i);
            if (isTriplet(Arrays.copyOfRange(nums, i, i + 3))) {
                range--;
                i--;
                System.out.println("i: " + i);
                System.out.println("BEFORE:" + Arrays.toString(nums));

                for (int j = i + 2; j < nums.length - 1; j++) {
                    nums[j] = 10001;
                    int temp = nums[j];
                    nums[j] = nums[j + 1];
                    nums[j + 1] = temp;
                }
                System.out.println("AFTER:" + Arrays.toString(nums));
            }
            if (nums.length - i <= 3)
                return range;
        }
        System.out.println("final: " + Arrays.toString(nums));

        return range;
    }

    public boolean isTriplet(int[] arr) {
        System.out.println("triplet check: " + Arrays.toString(arr));
        return Arrays.stream(arr).distinct().count() == 1;
    }

    public int[] twoSum(int[] numbers, int target) {

        int left = 0;
        int right = numbers.length - 1;

        while (left < right) {

            if (numbers[left] + numbers[right] == target) {
                return new int[]{left + 1, right + 1};

            } else if (numbers[left] + numbers[right] > target) {
                right--;
            } else {
                left++;
            }
        }
        return null;
    }

    public int rob(int[] nums) {

        int result = 0;
        int lastIndex = 0;
        // 2,7,9,3,1

        for (int i = 0; i < nums.length - 1; i++) {
            result = 0;
            for (int j = i; j < nums.length; j++) {
                if (j == 0) {
                    System.out.println("added " + nums[i] );
                    result += nums[i];
                }
                var list = getMax(nums, j);

                System.out.println("last " + lastIndex + " -> " + list);
                if (list.get(0) - lastIndex > 1) {

                    lastIndex = j;
                    result += list.get(1);

                    System.out.println(nums[i] + " added");
                }

                if (nums.length - lastIndex == 1)
                    break;

            }

          }


        return 15;
    }

    public List<Integer> getMax(int[] arr, int beginIndex) {

        int max = arr[beginIndex];
        int index = beginIndex;

        for (int i = beginIndex; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
                index = i;
            }
        }

        return List.of(index, max);
    }

    public static void main(String[] args) {

        Test test = new Test();

        System.out.println(ChronoUnit.MINUTES.between(LocalDateTime.now(),LocalDateTime.now().plusHours(1)));
        /*System.out.println(test.rob(new int[]{2, 7, 9, 3, 1}));*/


    }


}
