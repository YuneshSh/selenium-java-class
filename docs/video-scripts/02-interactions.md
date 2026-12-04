# Interactions: inputs, dropdowns, checkboxes: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson02InteractionsTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Interactions** | Typing, selecting and ticking boxes. The everyday commands of every UI test. |
| 0:10 | Run typeClearAndReadInputs | sendKeys appends, so clear first. Read an input's value with getDomProperty value, not getText. |
| 0:22 | Run selectDropdown | A real select element gets the Select class: by visible text, by value, or by index. |
| 0:34 | Run multiSelect | Multi-select adds getAllSelectedOptions and deselect. |
| 0:46 | Run customDropdownWithoutSelect | This dropdown is built from divs, so Select can't help. Click to open, then click the option. |
| 0:58 | Run radioButtonsAndCheckboxes | A click toggles a checkbox. Check isSelected before you click. |
| 1:12 | Text overlay: **Interview tip** | getText is visible text. getDomProperty value is what's in the input right now. |
| 1:22 | Closing card | Real select: Select class. Anything else: click, then click. Try it yourself: `mvn test -Dtest=Lesson02InteractionsTest`. |

## Interview soundbite

> For a real <select> use the Select class; for a custom dropdown, click to open and click the option.
