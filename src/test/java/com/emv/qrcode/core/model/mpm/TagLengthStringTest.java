/*
 * Copyright 2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.emv.qrcode.core.model.mpm;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

public class TagLengthStringTest {

  @Test
  public void testSuccessToString() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("02");
    tagLengthString.setValue("1234");

    assertThat(tagLengthString.toString(), equalTo("02041234"));
    assertThat(new TagLengthString("02", "1234").toString(), equalTo("02041234"));
  }

  @Test
  public void testSuccessToStringWhenValueIsNull() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("02");
    tagLengthString.setValue(null);

    assertThat(tagLengthString.toString(), equalTo(StringUtils.EMPTY));
  }

  @Test
  public void testSuccessToStringWhenValueIsEmpty() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("02");
    tagLengthString.setValue(StringUtils.EMPTY);

    assertThat(tagLengthString.toString(), equalTo(StringUtils.EMPTY));
  }

  @Test
  public void testSuccessToStringWithChineseCharacters() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("59");
    tagLengthString.setValue("北京");

    assertThat(tagLengthString.toString(), equalTo("5902北京"));
    assertThat(tagLengthString.getLength(), equalTo(2));
  }

  @Test
  public void testSuccessToStringWithMultipleChineseCharacters() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("01");
    tagLengthString.setValue("最佳运输");

    assertThat(tagLengthString.toString(), equalTo("0104最佳运输"));
    assertThat(tagLengthString.getLength(), equalTo(4));
  }

  @Test
  public void testSuccessToStringWithSupplementalCharacters() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("01");
    tagLengthString.setValue("😊");

    assertThat(tagLengthString.toString(), equalTo("0101😊"));
    assertThat(tagLengthString.getLength(), equalTo(1));
  }

  @Test
  public void testSuccessToStringWithMixedCharacters() {
    final TagLengthString tagLengthString = new TagLengthString();

    tagLengthString.setTag("01");
    tagLengthString.setValue("你好😊World");

    assertThat(tagLengthString.toString(), equalTo("0108你好😊World"));
    assertThat(tagLengthString.getLength(), equalTo(8));
  }

}
