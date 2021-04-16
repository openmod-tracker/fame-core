package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import java.util.Random;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.util.RandDetail;

public class ParameterTreeBuilderTest {

	Random random = new Random();
	RandDetail randDetail = new RandDetail();
	int maxNameLength = 5;
	boolean useLettersForNames = true;
	boolean useNumbersForNames = false;
	int maxChiledrenNumber = 10;
	int maxTreeDepth = 10;

	public String randName() {
		return RandomStringUtils.random(maxNameLength, useLettersForNames, useNumbersForNames);
	}

	public String[] randNames() {
		int arrayLength = random.nextInt(10);
		String[] names = new String[arrayLength];
		for (int i = 0; i < arrayLength; i++) {
			names[i] = randName();
		}
		return names;
	}

	public ParameterTreeBuilder randParameterTB() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(randDetail.getInstance());
		return randParameterTB(parameterTreeBuilder);
	}

	public ParameterTreeBuilder randParameterTB(ParameterTreeBuilder parameterTreeBuilder) {
		int randChildNummer = random.nextInt(maxChiledrenNumber);
		for (int i = 0; i < randChildNummer; i++) {
			int randTreeDepth = random.nextInt(maxTreeDepth);
			for (int j = 0; j < randTreeDepth; j++) {
				parameterTreeBuilder.addLower(randDetail.getInstance(), randName());
			}
			parameterTreeBuilder.up(randTreeDepth);
		}
		return parameterTreeBuilder;
	}

	@Test
	public void testBuildWithDetailCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				ParameterTree parameterTree = parameterTreeBuilder.build();
				assertEquals(parameterTree.getName(), null);
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.root(), parameterTree);
				assertEquals(parameterTree.parent, null);
			}
		}
	}

	@Test
	public void testBuildWithDetailFail() {
		RuntimeException re = assertThrows(RuntimeException.class,
				() -> ParameterTree.builder(new Detail(DataType.ENUM)).build());
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}

	@Test
	public void testAddWithDetailCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				String[] testNames = {"name1", "name2", "name3"};
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				parameterTreeBuilder.add(detail, testNames);
				ParameterTree parameterTree = parameterTreeBuilder.build();
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.getInnerParameters().size(), testNames.length);
				for (int i = 0; i < parameterTree.getInnerParameters().size(); i++) {
					// Remark1:
					// Normally one should first apply the method "sanitise()" on the testNames, sanitise() is however private.
					// To see impact of this problem, use for example a name with space, for example change 'name1' t 'name1 ' in testNames.
					// ToDo: design a general and up-to-date solution for this situation, namely testing methods that calls other private methods
					assertEquals(parameterTree.getInnerParameters().get(i).getName(), testNames[i]);
					assertEquals(parameterTree.getInnerParameters().get(i).getDetail(), detail);
				}
			}
		}
	}

	@Test
	public void testAddCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				String[] testNames = {"name1", "name2", "name3"};
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				parameterTreeBuilder.add(testNames);
				ParameterTree parameterTree = parameterTreeBuilder.build();
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.getInnerParameters().size(), testNames.length);
				for (int i = 0; i < parameterTree.getInnerParameters().size(); i++) {
					// Same remark as Remark1 in testAddCorrect()
					assertEquals(parameterTree.getInnerParameters().get(i).getName(), testNames[i]);
					assertEquals(parameterTree.getInnerParameters().get(i).getDetail(), detail);
				}
			}
		}
	}

	@Test
	public void testAddWithParameterTreeAndNameCorrect() {
		ParameterTreeBuilder caller = randParameterTB();
		ParameterTree input1 = randParameterTB().build();
	  String input2 = randName();
		ParameterTreeBuilder result = caller.add(input1, input2);
		assertEquals(result, caller);
	}

	@Test
	public void testAddLowerWithDetailCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				String testName = "name";
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				for (DataType t2 : DataType.values()) {
					if (t2 != DataType.ENUM) {
						Detail detail2 = new Detail(t2);
						parameterTreeBuilder.addLower(detail2, testName);
						ParameterTree parameterTree = parameterTreeBuilder.build();

						// Same remark as Remark1 in testAddCorrect()
						assertEquals(parameterTree.getDetail(), detail);
						assertEquals(parameterTree.getInnerParameters().get(0).getName(), testName);

						// This assertion produces an error. The error shows that the reference of detail object of the parameter we
						// add via addLower() is different from that is actually added. This is due to the fact that addlower()
						// adds only independent copies of the hand over parameters
						// ToDo: I suggest to solve this problem by correcting the isEquals method of the Detail class, at least.
						assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail2);
					}
				}
			}
		}
	}

	@Test
	public void testAddLowerCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				String testName = "name";
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				parameterTreeBuilder.addLower(testName);
				ParameterTree parameterTree = parameterTreeBuilder.build();

				// Same remark as Remark1 in testAddCorrect()
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.getInnerParameters().get(0).getName(), testName);
			}
		}
	}

	@Test
	public void testUpCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(randDetail.getInstance());
		ParameterTree pointer1 = parameterTreeBuilder.build();
		parameterTreeBuilder.addLower(randDetail.getInstance(), randName());
		ParameterTree pointer2 = parameterTreeBuilder.build();
		parameterTreeBuilder.addLower(randDetail.getInstance(), randName());

		// Here is an interesting design problem/side-effect. The two following assertions should both fail in this order and only pass in the opposite
		// order.
		// The reason of this effect is that in order to evaluate the method up() we need to transform the parameterTreeBuilder to a parameterTree via the
		// method build(), however the method build() modifies the effects of method up().
		assertEquals(parameterTreeBuilder.up().build(), pointer1);
		assertEquals(parameterTreeBuilder.up().build(), pointer2);
	}

	@Test
	public void testUpWithIndexCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(randDetail.getInstance());
		ParameterTreeBuilder pointer1 = parameterTreeBuilder;
		parameterTreeBuilder.addLower(randDetail.getInstance(), randName());
		ParameterTreeBuilder pointer2 = parameterTreeBuilder;
		parameterTreeBuilder.addLower(randDetail.getInstance(), randName());

		// This assertion fails due to a bug in up(int level)
		assertEquals(parameterTreeBuilder.up(2).build(), pointer1.build());
	}
}
