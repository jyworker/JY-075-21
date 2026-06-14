# 修复 TLV length 字段计算错误

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21

---

**User**

修复  TagLengthString.toString()  中  merchantName  含中文等多字节字符时，TLV length 字段使用字节长度（ getBytes("UTF-8").length ）而非字符数计算，导致接收方解析 length 偏移、后续字段解码错位的问题，应统一以 Unicode 字符数作为 length 值。

**Assistant**

我来帮你修复这个问题。首先让我查找 `TagLengthString` 类的定义和实现。

让我读取 `TagLengthString.java` 的完整内容来确认当前实现：


现在让我检查一下 `TLVUtils` 中 length 是如何被解析和使用的，以及查看测试文件：



让我搜索一下代码库中是否有使用 `getBytes` 计算长度的地方，以及检查其他相关类的 `toString` 实现：




让我搜索一下 `merchantName` 字段的使用位置，以及检查其他相关类的 `toString` 方法是否有类似问题：





让我查看 `TLV` 接口的定义以及 `getLength` 方法的实现：






现在我已经完全理解了问题。让我更新分析并开始修复：

**问题分析**：
1. 当前 `TagLengthString.toString()` 使用 `value.length()` 计算长度，这返回的是 UTF-16 代码单元数量
2. 对于 BMP 字符（包括常用中文字符）这没问题，但对于补充字符（如 emoji）会返回 2 而不是 1
3. 用户要求统一使用 **Unicode 字符数（代码点数量）** 作为 length 值
4. 同时需要确保解析逻辑也能正确处理代码点数量的 length

让我先更新 Todo 状态，然后编写测试用例验证问题：


首先，让我添加测试用例来验证中文字符和补充字符的情况：






现在让我运行测试来验证当前代码的问题：








测试确认了问题！补充字符 😊 返回 length = 2 而不是 1，混合字符串返回 9 而不是 8。现在让我更新 Todo 并开始修复：



现在让我修复 `TagLengthString.toString()` 方法：








现在修复 `TLV.getLength()` 默认方法：










现在修复 `TLVUtils` 中的解析逻辑，使其能正确处理基于代码点数量的 length：












现在我需要检查并修复其他模板类中类似的 length 计算问题。让我查看这些类的实现：




这些模板类也有同样的问题，都需要修复以使用代码点数量。让我一并修复：












让我检查是否还有其他模板类需要修复：








还有一个 `PaymentSystemSpecificTemplate` 需要修复：











现在让我运行测试来验证修复：


















太好了！TagLengthStringTest 全部通过。现在让我运行更多相关测试，特别是涉及中文字符和解析的测试：














很好！现在让我运行更广泛的测试，确保修复没有破坏其他功能：
















MPM 模块的所有测试都通过了！现在让我运行整个项目的测试，确保修复没有破坏任何其他功能：



















所有测试都通过了！现在让我添加一个 TLVUtils 的测试用例来验证包含补充字符的解析是否正确，然后完成任务：




















现在让我运行新添加的 TLVUtils 测试：
























测试偏移量计算有误，让我修正测试用例中的偏移量：


















同样修正上一个测试用例的偏移量：




















现在重新运行测试：


























太好了！现在让我运行整个项目的测试确保所有功能正常：


























所有测试都通过了！现在让我运行代码检查确保代码质量：




























没有诊断错误。让我更新 Todo 状态并总结修复工作：






























## 修复完成

已成功修复 `TagLengthString.toString()` 中 `merchantName` 含中文等多字节字符时 TLV length 字段计算错误的问题。

### 问题分析

原代码使用 `String.length()` 计算长度，该方法返回的是 UTF-16 代码单元数量：
- 对于 BMP 字符（包括常用中文）：返回值等于字符数
- 对于补充字符（如 emoji 😊）：返回 2（代理对数量），但实际 Unicode 字符数是 1
- 如果误用 `getBytes("UTF-8").length`：会返回字节数，导致更严重的解析错误

### 修复内容

**1. 核心编码修复**

| 文件 | 修改说明 |
|------|----------|
| [TagLengthString.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/core/model/mpm/TagLengthString.java#L71-L72) | 使用 `value.codePointCount(0, value.length())` 计算 Unicode 字符数 |
| [TLV.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/core/model/TLV.java#L51-L56) | 修复默认 `getLength()` 方法 |

**2. 解析逻辑修复**

| 文件 | 修改说明 |
|------|----------|
| [TLVUtils.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/core/utils/TLVUtils.java#L106-L125) | 使用 `String.offsetByCodePoints()` 将代码点数量转换为正确的 char 索引位置 |

**3. 模板类修复**（全部使用 `codePointCount` 计算 length）
- [MerchantAccountInformationTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/model/mpm/MerchantAccountInformationTemplate.java)
- [MerchantInformationLanguageTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/model/mpm/MerchantInformationLanguageTemplate.java)
- [AdditionalDataFieldTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/model/mpm/AdditionalDataFieldTemplate.java)
- [UnreservedTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/model/mpm/UnreservedTemplate.java)
- [PaymentSystemSpecificTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/main/java/com/emv/qrcode/model/mpm/PaymentSystemSpecificTemplate.java)

**4. 新增测试用例**
- [TagLengthStringTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/test/java/com/emv/qrcode/core/model/mpm/TagLengthStringTest.java)：验证中文字符、补充字符（emoji）、混合字符的编码
- [TLVUtilsTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-21/src/test/java/com/emv/qrcode/core/utils/TLVUtilsTest.java)：验证多字节字符的解析正确性

### 验证结果

✅ 所有测试通过（包括新增测试和原有测试）  
✅ 无代码诊断错误  
✅ length 字段统一使用 Unicode 字符数（代码点数量），彻底解决了解析偏移和字段错位问题

---

