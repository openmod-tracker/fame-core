package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

/** Tests of Detail
 * 
 * @author Achraf El Ghazi and Christoph Schimeczek */
public class DetailTest {
	private enum Dummy {
		A, B
	}

	private Detail detail;
	private EnumWrapper<?> enumWrapperMock;
	private List<?> arguments;
	private DetailBuilder detailBuilder;

	@Before
	public void setUp() {
		enumWrapperMock = mock(EnumWrapper.class);
	}

	@Test
	public void getEnumFromString_CallsEnumWrapper() {
		detail = new Detail(DataType.ENUM, true);
		detail.setEnum(enumWrapperMock);
		doReturn(Dummy.A).when(enumWrapperMock).getEnum("AnyString");
		assertEquals(Dummy.A, detail.getEnumFromString("AnyString"));
		verify(enumWrapperMock, times(1)).getEnum("AnyString");
	}

	@Test
	public void getEnumFromString_FailsNoEnum() {
		detail = new Detail(DataType.DOUBLE, true);
		assertThrowsFatalMessage(Detail.NOT_AN_ENUM, () -> detail.getEnumFromString("AnyString"));
	}
	
	@Test
	public void set_CallsBuilderDataType() {
		withMockedDetailBuilderCall(() -> detailBuilder = Detail.set(DataType.DOUBLE));
		assertEquals(arguments.get(0), DataType.DOUBLE);
		assertNotNull(detailBuilder);
	}
	
	/** Mocks the Constructor of {@link DetailBuilder} to save its arguments to {@link #arguments} */
	private void withMockedDetailBuilderCall(Runnable runnable) {
		try (MockedConstruction<DetailBuilder> mocked = mockConstruction(DetailBuilder.class, (mock, context) -> {
			arguments = context.arguments();
		})) {
			runnable.run();
		}
	}
	
	@Test
	public void set_CallsBuilderEnum() {
		withMockedDetailBuilderCall(() -> detailBuilder = Detail.set(Dummy.class));
		assertEquals(arguments.get(0), Dummy.class);
		assertNotNull(detailBuilder);
	}
}
