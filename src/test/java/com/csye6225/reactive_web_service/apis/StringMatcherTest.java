package com.csye6225.reactive_web_service.apis;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasToString;
import static org.hamcrest.Matchers.typeCompatibleWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.arrayWithSize;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItemInArray;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.arrayContainingInAnyOrder;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasValue;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.sameInstance;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anyOf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.samePropertyValuesAs;

import org.junit.jupiter.api.Test;

public class StringMatcherTest {

    // Comparing strings

    @Test
    public void given2strings_whenEqual_thenCorrect() {
        String a = "foo";
        String b = "FOO";
        assertThat(a, equalToIgnoringCase(b));
    }


    // Comparing objects

    class Person {
        private String firstName;
        private String address;

        Person(String firstName, String address) {
            this.firstName = firstName;
            this.address = address;
        }

        @Override
        public String toString() {
            return String.format("Person{name='{0}', address='{1}'}", firstName, address);
        }
    }

    class Animal {}

    class Cat extends Animal {}

    @Test
    public void givenBean_whenToStringReturnsRequiredString_thenCorrect() {
        Person person = new Person("Barrack", "Washington");
        String str = person.toString();
        assertThat(person, hasToString("Person{name='Barrack', address='Washington'}"));
    }

    @Test
    public void given2Classes_whenOneInheritsFromOther_thenCorrect() {
        assertThat(Cat.class, typeCompatibleWith(Animal.class));
    }

    // Comparing beans

    @Test
    public void givenBean_whenHasValue_thenCorrect() {
        Person person = new Person("Baeldung", "25");
        assertThat(person, hasProperty("firstName"));
    }

    @Test
    public void givenBean_whenHasCorrectValue_thenCorrect() {
        Person person = new Person("Baeldung", "New York");
        assertThat(person, hasProperty("address", equalTo("New York")));
    }

    @Test
    public void given2Beans_whenHavingSameValues_thenCorrect() {
        Person person1 = new Person("Baeldung", "New York");
        Person person2 = new Person("Baeldung", "New York");
        assertThat(person2, samePropertyValuesAs(person1));
    }

    // Comparing collections and arrays

    // collection 
    @Test
    public void givenCollection_whenEmpty_thenCorrect() {
        List<String> emptyList = new ArrayList<>();
        assertThat(emptyList, empty());
    }

    @Test
    public void givenAList_whenChecksSize_thenCorrect() {
        List<String> hamcrestMatchers = Arrays.asList(
            "collections", "beans", "text", "number");
        
        assertThat(hamcrestMatchers, hasSize(4));
    }

    // array

    @Test
    public void givenArray_whenChecksSize_thenCorrect() {
        String[] hamcrestMatchers = {"collections", "beans", "text", "number"};
        assertThat(hamcrestMatchers, arrayWithSize(4));
    }

    // collection 

    @Test
    public void givenAListAndValues_whenChecksListForGivenValues_thenCorrect() {
        List<String> hamcrestMatchers = Arrays.asList(
            "collections", "beans", "number");
        assertThat(hamcrestMatchers, containsInAnyOrder("beans", "text", "collections", "number"));
    }

    @Test
    public void givenAListAndValues_whenChecksListForGivenValuesWithOrder_thenCorrect() {
        List<String> hamcrestMatchers = Arrays.asList("collections", "beans", "text", "number");
        assertThat(hamcrestMatchers, contains("collections", "beans", "text", "number"));
    }

    // array 

    @Test
    public void givenArrayAndValue_whenValueFoundInArray_thenCorrect() {
        String[] hamcrestMatchers = {"collections", "beans", "text", "number"};
        assertThat(hamcrestMatchers, hasItemInArray("text"));
    }

    @Test
    public void givenArrayValues_whenValuesFoundInArrayInOrder_thenCorrect() {
        String[] hamcrestMatchers = { "collections", "beans", "text", "number" };
        assertThat(hamcrestMatchers, arrayContainingInAnyOrder("beans", "collections", "number", "text"));
    }

    @Test
    public void givenArrayAndValues_whenValuesFoundInArray_thenCorrect() {
        String[] hamcrestMatchers = { "collections", "beans", "text", "number" };
        assertThat(hamcrestMatchers, arrayContaining("collections", "beans", "text", "number"));
    }

    // collection 

    @Test
    public void givenMapAndKey_whenKeyFoundInMap_thenCorrect() {
        Map<String, String> map = new HashMap<>();
        map.put("blogname", "baeldung");
        assertThat(map, hasKey("blogname"));
    }

    @Test
    public void givenMapAndValue_whenValueFoundInMap_thenCorrect() {
        Map<String, String> map = new HashMap<>();
        map.put("blogname", "baeldung");
        assertThat(map, hasValue("baeldung"));
    }

    @Test
    public void givenMapEntry_whenEntryFoundInMap_thenCorrect() {
        Map<String, String> map = new HashMap<>();
        map.put("blogname", "baeldung");
        assertThat(map, hasEntry("blogname", "baeldung"));
    }

    // Comparing numbers

    @Test
    public void givenAnInteger_whenGreaterThan0_thenCorrect() {
        assertThat(1, greaterThan(0));
    }

    @Test
    public void givenAnInteger_whenGreaterThanOrEqTo5_thenCorrect() {
        assertThat(5, greaterThanOrEqualTo(5));
    }

    @Test
    public void givenAnInteger_whenLessThan0_thenCorrect() {
        assertThat(-1, lessThan(0));
    }

    @Test
    public void givenAnInteger_whenLessThanOrEqTo5_thenCorrect() {
        assertThat(-1, lessThanOrEqualTo(5));
    }

    @Test
    public void givenADouble_whenCloseTo_thenCorrect() {
        assertThat(1.2, closeTo(1, 0.5));
    }

    // Comparing text

    @Test
    public void givenString_whenEmpty_thenCorrect() {
        String str = "";
        assertThat(str, is(emptyString()));
    }

    @Test 
    public void givenString_whenEmptyOrNull_thenCorrect() {
        String str = null;
        assertThat(str, is(emptyOrNullString()));
    }

    @Test
    public void given2Strings_whenEqualRegardlessWhiteSpace_thenCorrect() {
        String str1 = "text";
        String str2 = "text ";
        assertThat(str1.replaceAll("\\s+", ""), equalTo(str2.replaceAll("\\s+", "")));
    }

    @Test
    public void givenString_whenContainsGivenSubstring_thenCorrect() {
        String str = "calligraphy";
        assertThat(str, stringContainsInOrder(Arrays.asList("call", "graph")));
    }


    // THE CORE API used by third-party frameworks

    @Test
    public void given2Strings_whenIsEqualRegardlessWhiteSpace_thenCorrect() {
        String str1 = "text";
        String str2 = "text ";
        assertThat(str1.replaceAll("\\s+", ""), is(equalTo(str2.replaceAll("\\s+", ""))));
    }

    @Test
    public void given2Strings_whenIsEqual_thenCorrect() {
        String str1 = "text";
        String str2 = "text ";
        assertThat(str1, is(str2));
    }

    @Test
    public void given2Strings_whenIsNotEqualRegardlessWhiteSpace_thenCorrect() {
        String str1 = "text";
        String str2 = " texts ";
        assertThat(str1.replaceAll("//s+", ""), not(equalTo(str2.replaceAll("\\s+", ""))));
    }

    @Test
    public void given2Stirngs_whenNotEqual_thenCorrect() {
        String str1 = "text";
        String str2 = "texts";
        assertThat(str1, not(str2));
    }

    @Test
    public void givenAString_whenStartsWithAnotherGivenString_thenCorrect() {
        String str1 = "calligraphy";
        String str2 = "call";
        assertThat(str1, startsWith(str2));
    }

    @Test
    public void givenAString_whenEndsWithAnotherGivenString_thenCorrect() {
        String str1 = "calligraphy";
        String str2 = "phy";
        assertThat(str1, endsWith(str2));
    }

    @Test
    public void given2Objects_whenSameInstance_thenCorrect() {
        Cat cat = new Cat();
        assertThat(cat, sameInstance(cat));
    }

    @Test
    public void givenAnObject_whenInstanceOfGivenClass_thenCorrect() {
        Cat cat = new Cat();
        assertThat(cat, instanceOf(Cat.class));
    }

    @Test
    public void givenList_whenEachElementGreaterThan0_thenCorrect() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        int baseCase = 0;
        assertThat(list, everyItem(greaterThan(baseCase)));
    }

    @Test
    public void givenString_whenNotNull_thenCorrect() {
        String str = "notnull";
        assertThat(str, notNullValue());
    }

    @Test
    public void givenString_whenMeetsAnyOfGivenConditions_thenCorrect() {
        String str = "calligraphy";
        String start = "call";
        String end = "foo";
        assertThat(str, anyOf(startsWith(start), containsString(end)));
    }

    @Test
    public void givenString_whenMeetsAllOfGivenConditions_thenCorrect() {
        String str = "calligraphy";
        String start = "call";
        String end = "phy";
        assertThat(str, allOf(startsWith(start), endsWith(end)));
    }

    // defining and using custom matchers

    @Test
    public void givenInteger_whenAPositiveValue_thenCorrect() {
        int num = 1;
        assertThat(num, IsPositiveInteger.isAPositiveInteger());
    }    
    
}